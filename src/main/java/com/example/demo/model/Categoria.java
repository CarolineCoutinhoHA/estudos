package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public enum Categoria {
    PERECIVEL(7), FRESCO(30), CONGELADO(365 * 2), LIMPEZA(365 * 3), NAO_PERECIVEL(365), MASSA(180);
    
    private final int prazoMaximoDias;
    
    Categoria(int prazoMaximoDias) { 
        this.prazoMaximoDias = prazoMaximoDias; 
    }
    
    public boolean excedePrazoMaximo(LocalDate dataLote, LocalDate dataValidade) {
        long diasEntreDatas = ChronoUnit.DAYS.between(dataLote, dataValidade);
        return diasEntreDatas > this.prazoMaximoDias;
    }
    
    @JsonCreator 
    public static Categoria fromString(String value) {
        if (value == null || value.trim().isEmpty()) { 
            throw new IllegalArgumentException("Categoria não pode ser nula ou vazia."); 
        }
        try { 
            return Categoria.valueOf(value.trim().toUpperCase()); 
        } 
        catch (IllegalArgumentException e) { 
            throw new IllegalArgumentException("Valor de categoria inválido: " + value); 
        }
    }
    
    @JsonValue 
    public String toValue() { 
        return name(); 
    }
}