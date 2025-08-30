package br.com.dio.ui.custom.screen;

import br.com.dio.service.NotificerService;
import br.com.dio.ui.custom.input.NumberText;
import br.com.dio.model.Square;
import br.com.dio.service.BoardService;
import br.com.dio.ui.custom.button.CheckGameStatusButton;
import br.com.dio.ui.custom.button.FinishGameButton;
import br.com.dio.ui.custom.button.ResetButton;
import br.com.dio.ui.custom.frame.MainFrame;
import br.com.dio.ui.custom.panel.MainPanel;
import br.com.dio.ui.custom.panel.SudokuSector;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static br.com.dio.service.EventEnum.CLEAR_SPACE;
import static javax.swing.JOptionPane.QUESTION_MESSAGE;
import static javax.swing.JOptionPane.YES_NO_OPTION;
import static javax.swing.JOptionPane.showConfirmDialog;
import static javax.swing.JOptionPane.showMessageDialog;

public class MainScreen {

    private final static Dimension dimension = new Dimension(600, 600);

    private final BoardService boardService;
    private final NotificerService notificerService;

    private JButton checkGameStatusButton;
    private JButton finishGameButton;
    private JButton resetButton;

    public MainScreen(Map<String, String> gameConfig) {
        this.boardService = new BoardService(gameConfig);
        this.notificerService = new NotificerService();
    }

    public void buildMainScreen(){
        JPanel mainPanel = new MainPanel(dimension);
        JFrame mainFrame = new MainFrame(dimension, mainPanel);

        for (int l = 0; l < 9; l+=3) {
            var endLine = l + 2;
            for (int c = 0; c < 9; c+=3) {
                var endColumn = c + 2;
                var squares = getSquaresFromSector(boardService.getSquares(), c, endColumn, l, endLine);
                JPanel sector = generateSection(squares);
                mainPanel.add(sector);
            }
        }
        addFinishGameButton(mainPanel);
        addCheckGameStatusButton(mainPanel);
        addResetButton(mainPanel);
        mainFrame.revalidate();
        mainFrame.repaint();
    }

    private void addFinishGameButton(JPanel mainPanel) {
        finishGameButton = new FinishGameButton(e-> {
            if(boardService.gameIsFinished()){
                showMessageDialog(null, "Você venceu !");
                resetButton.setEnabled(false);
                checkGameStatusButton.setEnabled(false);
                finishGameButton.setEnabled(false);
            } else {
                showMessageDialog(null, "Tente novamente");
            }
        });
        mainPanel.add(finishGameButton);
    }

    private void addCheckGameStatusButton(JPanel mainPanel) {
        checkGameStatusButton = new CheckGameStatusButton(e ->{
            var hasErrors = boardService.hasErrors();
            var gameStatus = boardService.getStatus();
            var message = switch (gameStatus){
                case NON_STARTED -> "Jogo não foi iniciado";
                case INCOMPLETE -> "Jogo Incompleto";
                case COMPLETED -> "Jogo Completo";
            };
            message += hasErrors ? " e contém erros" : " e não contém erros";
            showMessageDialog(null, message);
        });
        mainPanel.add(checkGameStatusButton);
    }

    private void addResetButton(JPanel mainPanel) {
        resetButton = new ResetButton(e -> {
            var dialogResult = showConfirmDialog(
                    null,
                    "Reiniciar ?",
                    "Limpar",
                    YES_NO_OPTION,
                    QUESTION_MESSAGE
            );
            if(dialogResult == 0){
                boardService.reset();
                notificerService.notify(CLEAR_SPACE);
            }
        });
        mainPanel.add(resetButton);
    }

    private JPanel generateSection(final List<Square> squares){
        List<NumberText> fields = new ArrayList<>(squares.stream().map(NumberText::new).toList());
        fields.forEach(t -> notificerService.subscribe(CLEAR_SPACE, t));
        return new SudokuSector(fields);
    }

    private List<Square> getSquaresFromSector(final List<List<Square>> squares,
                                              final int initColumn, final int endColumn,
                                              final int initLine, final int endLine){
        List<Square> squareSector = new ArrayList<>();
        for (int l = initLine; l <= endLine; l++) {
            for (int c = initColumn; c <= endColumn; c++) {
                squareSector.add(squares.get(c).get(l));
            }
        }
        return squareSector;
    }
}
