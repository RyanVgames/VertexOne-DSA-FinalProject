/** Run using java ShoppingCartTest. No external test framework required. */
public final class ShoppingCartTest {
    private static int passed;
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        passed++;
    }
    private static void reject(Runnable operation) {
        try { operation.run(); } catch (IllegalArgumentException expected) { passed++; return; }
        throw new AssertionError("Expected validation error");
    }
    public static void main(String[] args) {
        ProductManager products = new ProductManager();
        Product rice = new Product(101,"Rice","Grains",50,1,100,"F001");
        Product mango = new Product(102,"Mango","Fruits",120,1,50,"F002");
        mango.minimumOrder = 2;
        products.add(rice); products.add(mango);
        ShoppingCart cart = new ShoppingCart(products);
        OrderManager manager = new OrderManager(products);
        User buyer = new User("B001","Buyer",Role.BUYER,"");
        reject(() -> manager.checkout(buyer,cart,"Address",PaymentMethod.CASH_ON_DELIVERY));
        reject(() -> cart.add(999,1)); reject(() -> cart.add(101,0)); reject(() -> cart.add(101,101));
        reject(() -> cart.add(102,1));
        cart.add(101,2); cart.add(101,3); cart.add(102,2);
        check(cart.items().size()==2 && cart.items().get(0).quantity==5,"Merge duplicates");
        check(cart.subtotal()==490,"Subtotal");
        check(rice.stock==100,"Cart does not deduct stock");
        cart.setQuantity(101,4); check(cart.subtotal()==440,"Update quantity");
        check(cart.remove(102) && cart.items().size()==1,"Remove product");
        cart.add(102,2);
        mango.stock=1;
        reject(() -> manager.checkout(buyer,cart,"Address",PaymentMethod.CASH_ON_DELIVERY));
        check(rice.stock==100 && !cart.isEmpty() && manager.all().isEmpty(),"Failed checkout leaves state intact");
        mango.stock=50; rice.price=55;
        reject(() -> manager.checkout(buyer,cart,"Address",PaymentMethod.CASH_ON_DELIVERY));
        cart.setQuantity(101,4);
        reject(() -> manager.checkout(buyer,cart," ",PaymentMethod.CASH_ON_DELIVERY));
        Order order=manager.checkout(buyer,cart,"Address",PaymentMethod.CASH_ON_DELIVERY);
        check(order.total()==460 && order.status==OrderStatus.PENDING,"Placed order");
        check(order.paymentStatus==PaymentStatus.UNPAID,"Payment record only");
        check(rice.stock==96 && mango.stock==48 && cart.isEmpty(),"Successful checkout");
        check(manager.ordersFor("B001").size()==1 && manager.ordersFor("B002").isEmpty(),"Buyer-specific history");
        rice.price=60; check(order.total()==460,"Historical price preserved");
        order.status=OrderStatus.CONFIRMED;
        check(manager.ordersFor("B001").get(0).status==OrderStatus.CONFIRMED,"Shared status visible");
        cart.add(101,1);
        check(manager.checkout(buyer,cart,"Address",PaymentMethod.GCASH).id==order.id+1,"Unique sequential IDs");
        System.out.println("PASS: " + passed + " checks.");
    }
}
