import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ProductManager {
    private List<Product> products = new ArrayList<>();
    private int[] weeklySales = new int[7]; // Mon to Sun
    private int nextId = 1;

    public ProductManager() {
        // Sample data
        addProduct("Laptop",     "Electronics", 55000, 12);
        addProduct("T-Shirt",    "Clothing",      499,  3);
        addProduct("Rice (5kg)", "Food",           280, 50);
    }
    public int[] getWeeklySales() {
    return weeklySales;
    }
    public void addProduct(String name, String category, double price, int stock) {
        products.add(new Product(nextId++, name, category, price, stock));
    }

    public boolean deleteProduct(int id) {
        return products.removeIf(p -> p.getId() == id);
    }

    public Product getById(int id) {
        return products.stream()
                       .filter(p -> p.getId() == id)
                       .findFirst().orElse(null);
    }

    public List<Product> search(String keyword, String category) {
        return products.stream()
            .filter(p -> p.getName().toLowerCase()
                          .contains(keyword.toLowerCase()))
            .filter(p -> category.equals("All") || p.getCategory().equals(category))
            .collect(Collectors.toList());
    }

    public int getTotalProducts() { return products.size(); }

    public int getTotalStock() {
        return products.stream().mapToInt(Product::getStock).sum();
    }

    public double getTotalValue() {
        return products.stream()
                       .mapToDouble(p -> p.getPrice() * p.getStock()).sum();
    }
    public void recordSale(int quantity) {
    int day = java.time.LocalDate.now().getDayOfWeek().getValue() - 1;
    weeklySales[day] += quantity;
    }
}