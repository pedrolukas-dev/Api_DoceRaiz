package com.doceraiz.service;

import com.doceraiz.exception.RegraNegocioException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URI;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Iterator;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
public class ProdutoImagemStorageService {

    private static final String URL_PATH = "/uploads/produtos/";
    private static final Pattern NOME_GERADO = Pattern.compile(
            "^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.(png|jpg|gif)$");
    private static final long PIXELS_MAXIMOS = 25_000_000L;

    private final Path diretorioConfigurado;
    private final String basePublica;
    private final URI uriBasePublica;
    private final long tamanhoMaximo;
    private volatile Path diretorioReal;

    public ProdutoImagemStorageService(
            @Value("${app.upload.dir}") String diretorio,
            @Value("${app.upload.public-base-url}") String basePublica,
            @Value("${app.upload.max-size-bytes}") long tamanhoMaximo) {
        this.diretorioConfigurado = Path.of(diretorio).toAbsolutePath().normalize();
        this.basePublica = normalizarBase(basePublica);
        this.uriBasePublica = URI.create(this.basePublica);
        this.tamanhoMaximo = tamanhoMaximo;
    }

    public String armazenar(MultipartFile arquivo) throws IOException {
        if (arquivo == null || arquivo.isEmpty()) {
            throw new RegraNegocioException("Selecione um arquivo de imagem.");
        }
        if (arquivo.getSize() > tamanhoMaximo) {
            throw new RegraNegocioException("A imagem excede o tamanho máximo permitido.");
        }

        byte[] conteudo = arquivo.getBytes();
        FormatoImagem formato = validarImagem(conteudo);
        Path diretorio = prepararDiretorio();
        String nome = UUID.randomUUID() + "." + formato.extensao;
        Path destino = diretorio.resolve(nome).normalize();
        if (!destino.getParent().equals(diretorio)) {
            throw new IOException("Caminho de armazenamento inválido.");
        }

        Path temporario = Files.createTempFile(diretorio, ".upload-", ".tmp");
        try {
            Files.write(temporario, conteudo);
            try {
                Files.move(temporario, destino, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(temporario, destino);
            }
        } finally {
            Files.deleteIfExists(temporario);
        }
        return basePublica + URL_PATH + nome;
    }

    public Resource carregar(String nome) throws IOException {
        Path arquivo = resolverNomeGerado(nome);
        if (!Files.isRegularFile(arquivo, LinkOption.NOFOLLOW_LINKS)
                || Files.isSymbolicLink(arquivo)) {
            throw new IOException("Imagem não encontrada.");
        }
        return new UrlResource(arquivo.toUri());
    }

    public MediaType mediaType(String nome) {
        String extensao = extensaoGerada(nome);
        return switch (extensao) {
            case "png" -> MediaType.IMAGE_PNG;
            case "jpg" -> MediaType.IMAGE_JPEG;
            case "gif" -> MediaType.IMAGE_GIF;
            default -> MediaType.APPLICATION_OCTET_STREAM;
        };
    }

    public void excluirSeGerenciada(String referencia) throws IOException {
        String nome = nomeDaUrlGerenciada(referencia);
        if (nome == null) return;
        Path arquivo = resolverNomeGerado(nome);
        if (Files.isSymbolicLink(arquivo)) return;
        Files.deleteIfExists(arquivo);
    }

    private FormatoImagem validarImagem(byte[] conteudo) {
        try (ImageInputStream entrada = ImageIO.createImageInputStream(new ByteArrayInputStream(conteudo))) {
            if (entrada == null) throw imagemInvalida();
            Iterator<ImageReader> leitores = ImageIO.getImageReaders(entrada);
            if (!leitores.hasNext()) throw imagemInvalida();
            ImageReader leitor = leitores.next();
            try {
                leitor.setInput(entrada, true, true);
                String formato = leitor.getFormatName().toLowerCase(Locale.ROOT);
                String extensao = switch (formato) {
                    case "png" -> "png";
                    case "jpeg", "jpg" -> "jpg";
                    case "gif" -> "gif";
                    default -> throw imagemInvalida();
                };
                int largura = leitor.getWidth(0);
                int altura = leitor.getHeight(0);
                if (largura < 1 || altura < 1 || (long) largura * altura > PIXELS_MAXIMOS) {
                    throw new RegraNegocioException("A resolução da imagem excede o limite permitido.");
                }
                if (leitor.read(0) == null) throw imagemInvalida();
                return new FormatoImagem(extensao);
            } finally {
                leitor.dispose();
            }
        } catch (IOException | RuntimeException ex) {
            if (ex instanceof RegraNegocioException regra) throw regra;
            throw imagemInvalida();
        }
    }

    private Path prepararDiretorio() throws IOException {
        Files.createDirectories(diretorioConfigurado);
        Path atual = diretorioConfigurado.toRealPath();
        synchronized (this) {
            if (diretorioReal == null) {
                diretorioReal = atual;
            } else if (!diretorioReal.equals(atual)) {
                throw new IOException("O diretório de armazenamento foi alterado durante a execução.");
            }
        }
        return atual;
    }

    private Path resolverNomeGerado(String nome) throws IOException {
        if (nome == null || !NOME_GERADO.matcher(nome).matches()) {
            throw new IOException("Referência de imagem inválida.");
        }
        Path diretorio = prepararDiretorio();
        Path arquivo = diretorio.resolve(nome).normalize();
        if (!arquivo.getParent().equals(diretorio)) {
            throw new IOException("Caminho de imagem inválido.");
        }
        return arquivo;
    }

    private String nomeDaUrlGerenciada(String referencia) {
        if (referencia == null) return null;
        try {
            URI uri = URI.create(referencia);
            String caminho = uri.getPath();
            if (!uriBasePublica.getScheme().equalsIgnoreCase(uri.getScheme())
                    || !uriBasePublica.getHost().equalsIgnoreCase(uri.getHost())
                    || uriBasePublica.getPort() != uri.getPort()
                    || uri.getQuery() != null || uri.getFragment() != null
                    || caminho == null || !caminho.startsWith(URL_PATH)) return null;
            String nome = caminho.substring(URL_PATH.length());
            return NOME_GERADO.matcher(nome).matches() ? nome : null;
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private String extensaoGerada(String nome) {
        if (nome == null || !NOME_GERADO.matcher(nome).matches()) {
            throw new IllegalArgumentException("Nome de imagem inválido.");
        }
        return nome.substring(nome.lastIndexOf('.') + 1);
    }

    private String normalizarBase(String base) {
        URI uri = URI.create(base);
        if (!uri.isAbsolute() || uri.getHost() == null
                || !("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()))
                || (uri.getPath() != null && !uri.getPath().isBlank() && !"/".equals(uri.getPath()))
                || uri.getQuery() != null || uri.getFragment() != null) {
            throw new IllegalArgumentException("app.upload.public-base-url deve conter somente a origem HTTP(S) da API.");
        }
        return base.replaceAll("/+$", "");
    }

    private RegraNegocioException imagemInvalida() {
        return new RegraNegocioException("Arquivo inválido. Envie uma imagem PNG, JPEG ou GIF válida.");
    }

    private record FormatoImagem(String extensao) {}
}
