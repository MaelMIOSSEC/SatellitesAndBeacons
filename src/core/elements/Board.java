package core.elements;

import java.util.List;

public class Board {
    private int width;
    private int height;
    private List<BoardElement> boardElements;
    private List<Field> fields;

    public Board(
            int width,
            int height,
            List<BoardElement> boardElements,
            List<Field> fields
    ) {
        this.width = width;
        this.height = height;
        this.boardElements = boardElements;
        this.fields = fields;
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public List<BoardElement> getBoardElements() {
        return boardElements;
    }

    public void setBoardElements(List<BoardElement> boardElements) {
        this.boardElements = boardElements;
    }

    public List<Field> getFields() {
        return fields;
    }

    public void setFields(List<Field> fields) {
        this.fields = fields;
    }
}
