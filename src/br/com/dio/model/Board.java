package br.com.dio.model;

import java.util.Collection;
import java.util.List;

import static br.com.dio.model.GameStatusEnum.COMPLETED;
import static br.com.dio.model.GameStatusEnum.INCOMPLETE;
import static br.com.dio.model.GameStatusEnum.NON_STARTED;
import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

public class Board {

    private final List<List<Square>> squares;

    public Board(List<List<Square>> squares) {
        this.squares = squares;
    }

    public List<List<Square>> getSquares() {
        return squares;
    }

    public GameStatusEnum getStatus(){
        //Verificando se não tem nenhum ocorrência na lista
        if(squares.stream().flatMap(Collection::stream)
                .noneMatch(s -> !s.isFixed() && nonNull(s.getActual()))){
            return NON_STARTED;
        }
        //Verificando se tem pelo menos uma ocorrência na lista
        return squares.stream().flatMap(Collection::stream)
                .anyMatch(s -> isNull(s.getActual())) ? INCOMPLETE : COMPLETED;
    }

    public boolean hasError(){
        if(getStatus() == NON_STARTED){
            return false;
        }

        //Verificar se algum espaço estiver vazio e se o número informado (actual) não é igual ao esperado (expected)
        return squares.stream().flatMap(Collection::stream)
                .anyMatch(s -> nonNull(s.getActual()) && !s.getActual().equals(s.getExpected()));
    }

    public boolean changeValue(final int column, final int line, final int value){
        var square = squares.get(column).get(line);
        //Verificando se é um espaço fixo (não editável)
        if (square.isFixed()){
            return false;
        }
        square.setActual(value);
        return true;
    }

    //Verificando e limpando o valor do espaço
    public boolean clearValue(final int column, final int line){
        var square = squares.get(column).get(line);
        if (square.isFixed()){
            return false;
        }
        square.clearSquare();
        return true;
    }

    //Resetando os espaços do jogo
    public void reset(){
        squares.forEach(c -> c.forEach(Square::clearSquare));
    }

    //Verifica se o jogo terminou
    public boolean gameIsFinished(){
        return !hasError() && getStatus().equals(COMPLETED);
    }
}
