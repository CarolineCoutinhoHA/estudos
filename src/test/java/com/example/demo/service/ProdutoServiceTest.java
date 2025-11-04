package com.example.demo.service;

import com.example.demo.dto.ProdutoRequestDTO;
import com.example.demo.dto.ProdutoResponseDTO;
import com.example.demo.exception.BusinessException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.mapper.ProdutoMapper;
import com.example.demo.model.Categoria;
import com.example.demo.model.Produto;
import com.example.demo.model.Role;
import com.example.demo.model.Usuario;
import com.example.demo.repository.ProdutoRepository;
import com.example.demo.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProdutoServiceTest {

    @Mock
    private ProdutoRepository produtoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private ProdutoMapper mapper;

    @InjectMocks
    private ProdutoService produtoService;

    private Usuario usuario;
    private Produto produto;
    private ProdutoRequestDTO produtoRequestDTO;
    private ProdutoResponseDTO produtoResponseDTO;

    @BeforeEach
    void setUp() {
        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNome("João");
        usuario.setEmail("joao@email.com");
        usuario.setRole(Role.ADMIN);

        produto = new Produto();
        produto.setId(1L);
        produto.setNome("Produto Teste");
        produto.setQuantidade(100);
        produto.setDisponivel(true);

        produtoRequestDTO = new ProdutoRequestDTO(
            "Produto Teste",
            "Descrição teste",
            1L,
            Categoria.NAO_PERECIVEL,
            LocalDate.now(),
            LocalDate.now().plusDays(60),
            50,
            BigDecimal.valueOf(10.00)
        );

        produtoResponseDTO = new ProdutoResponseDTO(
            1L, "Produto Teste", "Descrição teste", true,
            Categoria.NAO_PERECIVEL, LocalDate.now(), LocalDate.now().plusDays(60),
            50, BigDecimal.valueOf(10.00), null, null
        );
    }

    @Test
    void criarProduto_DeveRetornarProdutoResponseDTO_QuandoDadosValidos() {
        // Given
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(mapper.toEntity(produtoRequestDTO)).thenReturn(produto);
        when(produtoRepository.save(any(Produto.class))).thenReturn(produto);
        when(mapper.toResponseDTO(produto)).thenReturn(produtoResponseDTO);

        // When
        ProdutoResponseDTO resultado = produtoService.criarProduto(produtoRequestDTO);

        // Then
        assertNotNull(resultado);
        assertEquals("Produto Teste", resultado.nome());
        verify(produtoRepository).save(any(Produto.class));
    }

    @Test
    void criarProduto_DeveLancarResourceNotFoundException_QuandoUsuarioNaoExiste() {
        // Given
        when(usuarioRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, 
            () -> produtoService.criarProduto(produtoRequestDTO));
    }

    @Test
    void criarProduto_DeveLancarBusinessException_QuandoValidadeInsuficiente() {
        // Given
        ProdutoRequestDTO dtoInvalido = new ProdutoRequestDTO(
            "Produto Teste", "Descrição", 1L, Categoria.PERECIVEL,
            LocalDate.now(), LocalDate.now().plusDays(5), // Apenas 5 dias
            50, BigDecimal.valueOf(10.00)
        );

        // When & Then
        assertThrows(BusinessException.class, 
            () -> produtoService.criarProduto(dtoInvalido));
    }

    @Test
    void registrarVenda_DeveReduzirEstoque_QuandoQuantidadeDisponivel() {
        // Given
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));
        when(produtoRepository.save(any(Produto.class))).thenReturn(produto);
        when(mapper.toResponseDTO(produto)).thenReturn(produtoResponseDTO);

        // When
        ProdutoResponseDTO resultado = produtoService.registrarVenda(1L, 30);

        // Then
        assertNotNull(resultado);
        verify(produtoRepository).save(produto);
        assertEquals(70, produto.getQuantidade()); // 100 - 30
    }

    @Test
    void registrarVenda_DeveLancarBusinessException_QuandoEstoqueInsuficiente() {
        // Given
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));

        // When & Then
        assertThrows(BusinessException.class, 
            () -> produtoService.registrarVenda(1L, 150)); // Mais que o disponível
    }

    @Test
    void buscarPorId_DeveRetornarProduto_QuandoExiste() {
        // Given
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));
        when(mapper.toResponseDTO(produto)).thenReturn(produtoResponseDTO);

        // When
        ProdutoResponseDTO resultado = produtoService.buscarPorId(1L);

        // Then
        assertNotNull(resultado);
        assertEquals(1L, resultado.id());
    }

    @Test
    void buscarPorId_DeveLancarResourceNotFoundException_QuandoNaoExiste() {
        // Given
        when(produtoRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, 
            () -> produtoService.buscarPorId(1L));
    }
}