package com.egon.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.egon.model.Troca;

public interface TrocaRepository extends JpaRepository<Troca, UUID> {

    boolean existsByVantagemId(UUID vantagem);

    boolean existsByVantagemEmpresaId(UUID empresa);

    boolean existsByAlunoId(UUID aluno);

}
