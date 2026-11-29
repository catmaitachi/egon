package com.egon.service;

import java.util.Comparator;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.egon.model.CarteirasDoResgate;
import com.egon.model.Resgate;
import com.egon.model.TrocaDebito;
import com.egon.repository.CarteiraRepository;
import com.egon.repository.ProfessorRepository;
import com.egon.repository.TrocaDebitoRepository;

import lombok.RequiredArgsConstructor;

/**
 * As carteiras que os estados do resgate movimentam. Trava professor e depois carteira, na ordem
 * de id do professor: a mesma ordem do resgate e dos envios, para duas operações nunca se
 * esperarem em círculo.
 */
@Component
@RequiredArgsConstructor
class MovimentoDeEgos implements CarteirasDoResgate {

    private final TrocaDebitoRepository debitos;
    private final ProfessorRepository professores;
    private final CarteiraRepository carteiras;

    @Override
    public void estornar(Resgate resgate) {
        UUID aluno = resgate.getTroca().getAluno().getId();
        debitos.findByTrocaId(resgate.getTroca().getId()).stream()
                .sorted(Comparator.comparing((TrocaDebito d) -> d.getProfessor().getId()))
                .forEach(debito -> {
                    UUID professor = debito.getProfessor().getId();
                    professores.findBloqueadoById(professor).orElseThrow();
                    carteiras.findBloqueadaByAlunoIdAndProfessorId(aluno, professor).orElseThrow().creditar(debito.getValor());
                });
    }

}
