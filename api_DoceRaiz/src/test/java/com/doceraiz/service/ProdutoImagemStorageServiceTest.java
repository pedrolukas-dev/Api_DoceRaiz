package com.doceraiz.service;

import com.doceraiz.exception.RegraNegocioException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ProdutoImagemStorageServiceTest {

    @TempDir
    Path diretorio;

    private ProdutoImagemStorageService storage;

    @BeforeEach
    void configurar() {
        storage = new ProdutoImagemStorageService(
                diretorio.toString(), "http://localhost:8080", 1024 * 1024);
    }

    @Test
    void armazenaImagemValidadaComNomeGeradoEUrlPublica() throws Exception {
        String url = storage.armazenar(imagemPng("../../nome-controlado.png"));

        assertTrue(url.matches("http://localhost:8080/uploads/produtos/[0-9a-f-]{36}\\.png"));
        String nome = url.substring(url.lastIndexOf('/') + 1);
        assertTrue(storage.carregar(nome).exists());
        assertEquals("image/png", storage.mediaType(nome).toString());
        try (var arquivos = Files.list(diretorio)) {
            assertEquals(1, arquivos.count());
        }
    }

    @Test
    void rejeitaConteudoQueNaoSejaImagemMesmoComTipoEExtensaoFalsos() {
        var arquivoFalso = new MockMultipartFile(
                "arquivo", "foto.png", "image/png", "isto não é uma imagem".getBytes());

        assertThrows(RegraNegocioException.class, () -> storage.armazenar(arquivoFalso));
    }

    @Test
    void rejeitaArquivoAcimaDoLimiteConfigurado() throws Exception {
        storage = new ProdutoImagemStorageService(diretorio.toString(), "http://localhost:8080", 8);

        assertThrows(RegraNegocioException.class, () -> storage.armazenar(imagemPng("foto.png")));
    }

    @Test
    void excluiSomenteReferenciaGerenciadaEImpedeTraversal() throws Exception {
        String url = storage.armazenar(imagemPng("foto.png"));
        String nome = url.substring(url.lastIndexOf('/') + 1);
        Path imagem = diretorio.resolve(nome);
        Path externa = diretorio.getParent().resolve("arquivo-externo.txt");
        Files.writeString(externa, "preservar");

        storage.excluirSeGerenciada("https://outro-host/uploads/produtos/" + nome);
        assertTrue(Files.exists(imagem));
        storage.excluirSeGerenciada("http://localhost:8080/uploads/produtos/../../arquivo-externo.txt");
        assertTrue(Files.exists(externa));
        assertThrows(IOException.class, () -> storage.carregar("../arquivo-externo.txt"));

        storage.excluirSeGerenciada(url);
        assertFalse(Files.exists(imagem));
        assertEquals("preservar", Files.readString(externa));
    }

    private MockMultipartFile imagemPng(String nomeOriginal) throws IOException {
        BufferedImage imagem = new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ImageIO.write(imagem, "png", bytes);
        return new MockMultipartFile("arquivo", nomeOriginal, "image/png", bytes.toByteArray());
    }
}
