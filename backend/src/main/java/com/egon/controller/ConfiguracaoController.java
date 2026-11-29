package com.egon.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.egon.dto.ConfiguracoesRequest;
import com.egon.dto.ConfiguracoesResponse;
import com.egon.service.ConfiguracaoSistema;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/** 2.1: qualquer perfil lê (as telas mostram validade e limites); só o admin altera. */
@RestController
@RequestMapping("/configuracoes")
@RequiredArgsConstructor
public class ConfiguracaoController {

    private final ConfiguracaoSistema configuracao;

    @GetMapping
    ConfiguracoesResponse consultar() {
        return ConfiguracoesResponse.de(configuracao.consultar());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping
    ConfiguracoesResponse atualizar(@Valid @RequestBody ConfiguracoesRequest requisicao) {
        return ConfiguracoesResponse.de(configuracao.atualizar(requisicao.paraConfiguracoes()));
    }

}
