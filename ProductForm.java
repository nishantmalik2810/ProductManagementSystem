import javax.swing.*;
import java.awt.*;

public class ProductForm extends JDialog {
    private JTextField nameField   = new JTextField();
    private JTextField priceField  = new JTextField();
    private JTextField stockField  = new JTextField();
    private JComboBox<String> catBox = new JComboBox<>(
        new String[]{"Electronics","Clothing","Food","Furniture","Books","Other"});

    private boolean confirmed = false;

    public ProductForm(JFrame parent, String title, Product product) {
        super(parent, title, true);
        setLayout(new GridLayout(5, 2, 10, 10));
        setSize(350, 230);
        setLocationRelativeTo(parent);
        getContentPane().setBackground(Color.WHITE);

        add(new JLabel("Name:")); add(nameField);
        add(new JLabel("Category:")); add(catBox);
        add(new JLabel("Price (₹):")); add(priceField);
        add(new JLabel("Stock:")); add(stockField);

        JButton ok = new JButton("Save");
        JButton cancel = new JButton("Cancel");
        add(ok); add(cancel);

        // Pre-fill if editing
        if (product != null) {
            nameField.setText(product.getName());
            catBox.setSelectedItem(product.getCategory());
            priceField.setText(String.valueOf(product.getPrice()));
            stockField.setText(String.valueOf(product.getStock()));
        }

        ok.addActionListener(e -> {
            if (validateForm()) { confirmed = true; dispose(); }
        });
        cancel.addActionListener(e -> dispose());
    }

    private boolean validateForm() {
        try {
            if (nameField.getText().trim().isEmpty()) throw new Exception();
            Double.parseDouble(priceField.getText());
            Integer.parseInt(stockField.getText());
            return true;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Please fill all fields correctly.", "Error",
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    public boolean isConfirmed()  { return confirmed; }
    public String getProductName(){ return nameField.getText().trim(); }
    public String getCategory()   { return (String) catBox.getSelectedItem(); }
    public double getPrice()      { return Double.parseDouble(priceField.getText()); }
    public int getStock()         { return Integer.parseInt(stockField.getText()); }
}