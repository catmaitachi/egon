package com.egon.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.egon.model.ParametrosSistema;

public interface ParametrosSistemaRepository extends JpaRepository<ParametrosSistema, Integer> {

    /** Com as datas já carregadas: a leitura da subida roda fora de transação, e a coleção é preguiçosa. */
    @EntityGraph(attributePaths = "datasComemorativas")
    Optional<ParametrosSistema> findComDatasById(Integer id);

}
