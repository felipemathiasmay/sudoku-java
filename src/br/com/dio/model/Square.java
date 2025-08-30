package br.com.dio.model;

public class Square {

    private Integer actual;
    private final Integer expected;
    private boolean fixed;

    public Square(Integer expected, boolean fixed) {
        this.fixed = fixed;
        this.expected = expected;

        //Posição fixa, logo não pode ser alterada
        if(fixed){
            actual = expected;
        }
    }

    public Integer getActual() {
        return actual;
    }

    public void setActual(Integer actual) {
        //Se ele for uma posição fixa, não permitir edição
        if(fixed) return;
        this.actual = actual;
    }

    //Limpa o espaço
    public void clearSquare(){
        setActual(null);
    }

    public Integer getExpected() {
        return expected;
    }

    public boolean isFixed() {
        return fixed;
    }



}
