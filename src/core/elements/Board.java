package core.elements;

import core.eventHandler.EventHandler;

import java.util.List;

/**
 * Represents the 2D simulation environment containing all active elements (beacons and satellites)
 * and environmental fields within defined spatial boundaries.
 */
public class Board {
    private int width;
    private int height;
    private List<BoardElement> boardElements;
    private List<Field> fields;
    private EventHandler eventHandler;

    /**
     * Creates a new simulation board.
     *
     * @param width         board width (horizontal extent)
     * @param height        board height (maximum depth / orbital extent)
     * @param boardElements entities placed on the board
     * @param fields        environmental fields associated with the board
     */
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
        this.eventHandler = new EventHandler();
    }

    /**
     * Returns the board width.
     *
     * @return the horizontal width
     */
    public int getWidth() {
        return width;
    }

    /**
     * Sets the board width.
     *
     * @param width new horizontal width
     */
    public void setWidth(int width) {
        this.width = width;
    }

    /**
     * Returns the board height.
     *
     * @return the vertical height
     */
    public int getHeight() {
        return height;
    }

    /**
     * Sets the board height.
     *
     * @param height new vertical height
     */
    public void setHeight(int height) {
        this.height = height;
    }

    /**
     * Returns all elements currently on the board.
     *
     * @return list of board elements
     */
    public List<BoardElement> getBoardElements() {
        return boardElements;
    }

    /**
     * Replaces the list of elements on the board.
     *
     * @param boardElements new list of board elements
     */
    public void setBoardElements(List<BoardElement> boardElements) {
        this.boardElements = boardElements;
    }

    /**
     * Returns the environmental fields configured on the board.
     *
     * @return list of fields
     */
    public List<Field> getFields() {
        return fields;
    }

    /**
     * Replaces the environmental fields configured on the board.
     *
     * @param fields new list of fields
     */
    public void setFields(List<Field> fields) {
        this.fields = fields;
    }

    /**
     * Returns the event handler used by domain elements on this board.
     *
     * @return the board's event handler
     */
    public EventHandler getEventHandler() {
        return eventHandler;
    }

    /**
     * Replaces the event handler associated with this board.
     *
     * @param eventHandler new event handler
     */
    public void setEventHandler(EventHandler eventHandler) {
        this.eventHandler = eventHandler;
    }
}
