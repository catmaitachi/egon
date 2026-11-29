package com.egon.model;

/** A porta dos estados para as carteiras dos alunos: devolver o que um resgate tirou. */
public interface CarteirasDoResgate {

    /** Cada parte do pagamento ({@link TrocaDebito}) volta à carteira de onde saiu. */
    void estornar(Resgate resgate);

}
