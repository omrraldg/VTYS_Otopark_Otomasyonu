public class ComboBoxItem {
    private int id;
    private String value;

    public ComboBoxItem(int id, String value) {
        this.id = id;
        this.value = value;
    }

    public int getId() {
        return id;
    }

    @Override
    public String toString() {
        return value;
    }
}