package com.egon.model;

/** A porta dos estados e dos decorators para as carteiras dos alunos: devolver o que um resgate tirou. */
public interface CarteirasDoResgate {

    /** Cada parte do pagamento ({@link TrocaDebito}) volta à carteira de onde saiu. */
    void estornar(Resgate resgate);

    /**
     * Cashback (2.5): devolve {@code egos} do que o aluno pagou. O total devolvido num resgate nunca
     * passa de {@code valor cobrado - 1}; o que passar é cortado.
     */
    void devolver(Resgate resgate, int egos);

}
