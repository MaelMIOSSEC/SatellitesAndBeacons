package core.elements;

/**
 * Represents an environmental physical field associated with a {@link Board}.
 */
public class Field {
    private String type;

    /**
     * Creates a new environmental field of the given type.
     *
     * @param type physical field type identifier
     */
    public Field(String type) { this.type = type; }

    /**
     * Returns the type of this environmental field.
     *
     * @return field type
     */
    public String getType() { return type; }

    /**
     * Updates the type of this environmental field.
     *
     * @param type new field type
     */
    public void setType(String type) { this.type = type; }
}
