package main;

import model.Product;
import model.Sale;
import java.util.Scanner;
import model.Amount;

public class Shop {

    private Amount cash = new Amount (100.00);
    private Product[] inventory;
    private int numberProducts;
    private Sale[] sales;
    int j = 0; // Se creará aquí el contador de sales porque si forma parte del metodo este se reiniciara siempre a 0 por cada nueva venta.

    final static double TAX_RATE = 1.04; 

    public Shop() {
        inventory = new Product[10];
        sales = new Sale[10];
    }

    public static void main(String[] args) {
        Shop shop = new Shop();

        shop.loadInventory();

        Scanner scanner = new Scanner(System.in);
        int opcion = 0;
        boolean exit = false;

        do {
            System.out.println("\n");
            System.out.println("===========================");
            System.out.println("Menu principal miTienda.com");
            System.out.println("===========================");
            System.out.println("1) Contar caja");
            System.out.println("2) A\u00f1adir producto");
            System.out.println("3) A\u00f1adir stock");
            System.out.println("4) Marcar producto proxima caducidad");
            System.out.println("5) Ver inventario");
            System.out.println("6) Venta");
            System.out.println("7) Ver ventas");
            System.out.println("8) Ver total en ventas");
            System.out.println("9) Salir programa");
            System.out.print("Seleccione una opcion: ");
            opcion = scanner.nextInt();

            switch (opcion) {
                case 1:
                    shop.showCash();
                    break;

                case 2:
                    shop.addProduct();
                    break;

                case 3:
                    shop.addStock();
                    break;

                case 4:
                    shop.setExpired();
                    break;

                case 5:
                    shop.showInventory();
                    break;

                case 6:
                    shop.sale();
                    break;

                case 7:
                    shop.showSales();
                    break;
                    
                case 8:
                    shop.showSaleAmount();
                    break;

                case 9:
                    exit = true;
                    break;
                    
                default:
                    System.out.println("Invalid option!");
                    break;
            }
        } while (!exit);
    }
        
        

    /**
     * load initial inventory to shop
     */
    public void loadInventory() {
        
        Amount applePrice = new Amount(10.00);
        Amount pearPrice = new Amount(20.00);
        Amount burgerPrice = new Amount(30.00);
        Amount strawberryPrice = new Amount(5.00);
        
        
        addProduct(new Product("Manzana", applePrice, true, 10));
        addProduct(new Product("Pera", pearPrice, true, 20));
        addProduct(new Product("Hamburguesa", burgerPrice, true, 30));
        addProduct(new Product("Fresa", strawberryPrice, true, 20));
    }

    /**
     * show current total cash
     */
    private void showCash() {
        double totalCash = cash.getValue();
        
        for (Sale sale : sales) {
            if (sale != null) {
                totalCash = cash.getValue() + sale.getAmount().getValue();
            }
        }
        System.out.printf("Dinero actual: %.2f%n", totalCash);


    }

    /**
     * add a new product to inventory getting data from console
     */
    public void addProduct() {
        
        if (isInventoryFull()) {
            System.out.println("No se pueden a\u00f1adir mas productos");
            return;
        }
        Scanner scanner = new Scanner(System.in);
        System.out.print("Nombre: ");
        String name = scanner.nextLine();

        // si encuentra name en el inventario
        if (findProduct(name) != null) {
            // sout producto ya existe
            System.out.println(name + " ya existe en el inventario.");
            return;
        }


        System.out.print("Precio mayorista: ");
        double wholesalerPrice = scanner.nextDouble();
        Amount wholesalerAmount = new Amount(wholesalerPrice);
        System.out.print("Stock: ");
        int stock = scanner.nextInt();

        addProduct(new Product(name, wholesalerAmount, true, stock));
    }

    /**
     * add stock for a specific product
     */
    public void addStock() {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Seleccione un nombre de producto: ");
        String name = scanner.next();
        Product product = findProduct(name);

        if (product != null) {
            // ask for stock
            System.out.print("Seleccione la cantidad a a\u00f1adir: ");
            int stock = scanner.nextInt();
            // update stock product
            int totalStock = product.getStock() + stock;
            product.setStock(totalStock);
            System.out.println("El stock del producto " + name + " ha sido actualizado a " + product.getStock());

        } else {
            System.out.println("No se ha encontrado el producto con nombre " + name);
        }
    }

    /**
     * set a product as expired
     */
    private void setExpired() {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Seleccione un nombre de producto: ");
        String name = scanner.next();

        Product product = findProduct(name);
        // Modificar precio público aplicandole el tax rate 
        product.expire();

        if (product != null) {
            System.out.println("El precio del producto " + name + " ha sido actualizado a " + product.getPublicPrice().getValue() + product.getPublicPrice().getCurrency());

        }
    }

    /**
     * show all inventory
     */
    public void showInventory() {
        System.out.println("Contenido actual de la tienda:");
        System.out.println("-------------------------------");
        System.out.println(" ");
        for (Product product : inventory) {
            if (product != null) {
                System.out.println(product.getName() + " " + product.getPublicPrice().getValue() + product.getPublicPrice().getCurrency() + " | Stock " + product.getStock());
            }
        }
    }
    

    /**
     * make a sale of products to a client
     */
    public void sale() {
        
        int productCounter = 0;
        
        // ask for client name
        Scanner sc = new Scanner(System.in);
        System.out.print("Realizar venta, escribir nombre cliente: ");
        String client = sc.nextLine();

        // sale product until input name is not 0
        double totalAmount = 0.0;
        String name = "";
        
        // create array for products
        Product[] clientProducts = new Product[10];
        
        // Creamos el contador porque tiene de limite 10 elementos, pero capaz el cliente
        // no pone 10, entonces si pusiesemos un bucle estariamos llenando todas las posiciones.
        int i = 0;
        
        while (!name.equals("0") || (productCounter != 10)) {
            System.out.println("Introduce el nombre del producto, escribir 0 para terminar:");
            name = sc.nextLine();
            
            if (name.equals("0")) {
                break;
            }
            
            Product product = findProduct(name);
            boolean productAvailable = false;

            if (product != null && product.isAvailable()) {
                productAvailable = true;
                totalAmount += product.getPublicPrice().getValue();
                product.setStock(product.getStock() - 1);
                // if no more stock, set as not available to sale
                if (product.getStock() == 0) {
                    product.setAvailable(false);
                }
                System.out.println("Producto a\u00f1adido con Ã©xito");
                clientProducts[i] = product;
                i++;
                productCounter++;
            }
            
            if (productCounter == 10) {
                System.out.println("No te queda más espacio en el carrito!");
                break;
            }

            if (!productAvailable) {
                System.out.println("Producto no encontrado o sin stock");
            }
        }

        if (productCounter != 0) {
            // show cost total
            totalAmount = totalAmount * TAX_RATE;
            double totalCash = cash.getValue() + totalAmount;
            Amount totalCashed = new Amount(totalCash);
            // añadir lista productos a lista sales
            sales[j] = new Sale(client, clientProducts, totalCashed);
            System.out.println("Venta realizada con exito, total: " + totalAmount);
            j++;
        }


    }

    /**
     * show all sales
     */
    private void showSales() {
        boolean existingSales = false;
        
        System.out.print("Lista de ventas: ");
        for (Sale sale : sales) {
            if (sale != null) {
                System.out.println(sale);
                existingSales = true;
            }
        }
        
        if (!existingSales) {
            System.out.print("No hay ninguna venta registrada!");
        }
    }

    /**
     * add a product to inventory
     *
     * @param product
     */
    public void addProduct(Product product) {
        if (isInventoryFull()) {
            System.out.println("No se pueden a\u00f1adir mas productos, se ha alcanzado el maximo de " + inventory.length);
            return;
        }
        inventory[numberProducts] = product;
        numberProducts++;
    }

    /**
     * check if inventory is full or not
     *
     * @return true if inventory is full
     */
    public boolean isInventoryFull() {
        if (numberProducts == 10) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * find product by name
     *
     * @param name
     * @return product found by name
     */
    public Product findProduct(String name) {
        for (int i = 0; i < inventory.length; i++) {
            if (inventory[i] != null && inventory[i].getName().equals(name)) {
                return inventory[i];
            }
        }
        return null;
    }
    
    /**
     * check sales amount
     */
        private void showSaleAmount() {
        double totalAmount = 0.0;
        for (Sale sale : sales) {
            if (sale != null) {
                totalAmount += sale.getAmount().getValue();
            }
        }
        System.out.printf("Dinero de ventas actual: %.2f%n", totalAmount);


    }

}

