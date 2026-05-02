public class Product {
    private int id;
    private String name;
    private String category;
    private double price;
    private int stock;

    public Product(int id, String name, String category, double price, int stock) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.stock = stock;
    }

    // Getters
    public int getId()         { return id; }
    public String getName()    { return name; }
    public String getCategory(){ return category; }
    public double getPrice()   { return price; }
    public int getStock()      { return stock; }

    // Setters
    public void setName(String name)        { this.name = name; }
    public void setCategory(String cat)     { this.category = cat; }
    public void setPrice(double price)      { this.price = price; }
    public void setStock(int stock)         { this.stock = stock; }

    public String getStockStatus() {
        if (stock == 0)  return "Out of Stock";
        if (stock <= 5)  return "Low Stock";
        return "In Stock";
    }

    public Object[] toTableRow(int serial) {
        return new Object[]{ serial, name, category,
                             "₹" + String.format("%.2f", price),
                             stock, getStockStatus() };
    }
}