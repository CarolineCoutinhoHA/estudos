package com.example.demo.dto;

import com.example.demo.model.Role;
import jakarta.validation.constraints.*;

public record UsuarioRequestDTO(
    @NotBlank(message = "O nome é obrigatório")
    @Size(min = 2, max = 50, message = "O nome deve ter entre 2 e 50 caracteres")
    String nome,

    @NotBlank(message = "O email é obrigatório")
    @Email(message = "Email deve ter formato válido")
    @Size(max = 100, message = "Email pode ter no máximo 100 caracteres")
    String email,

    @NotBlank(message = "A senha é obrigatória")
    @Size(min = 6, message = "A senha deve ter pelo menos 6 caracteres")
    String senha,

    @NotNull(message = "O role é obrigatório")
    Role role
) { }