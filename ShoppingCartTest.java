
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
        testCartService();
        System.out.println("PASS: " + passed + " checks.");
    }
    private static void testCartService() {
        ProductManager products = new ProductManager();
        Product rice = new Product(101,"Rice","Grains",50,1,100,"F001");
        Product mango = new Product(102,"Mango","Fruits",120,1,50,"F002");
        products.add(rice); products.add(mango);
        java.util.Map<Integer,Product> lookup = new java.util.LinkedHashMap<>();
        lookup.put(101,rice); lookup.put(102,mango);
        ShopCartService service = new ShopCartService(lookup);
        OrderManager manager = new OrderManager(products);
        User buyer = new User("B001","Buyer",Role.BUYER,"");
        User other = new User("B002","Other Buyer",Role.BUYER,"");
        reject(() -> service.addItem("",101,1));
        reject(() -> service.addItem(buyer.id,999,1));
        reject(() -> service.addItem(buyer.id,101,0));
        reject(() -> service.addItem(buyer.id,101,Double.NaN));
        reject(() -> service.addItem(buyer.id,101,Double.POSITIVE_INFINITY));
        reject(() -> service.addItem(buyer.id,101,101));
        reject(() -> service.updateItemWeight(buyer.id,101,2));
        service.addItem(buyer.id,101,2.5);
        service.addItem(buyer.id,101,0.5);
        service.addItem(buyer.id,102,1.25);
        service.addItem(other.id,101,2);
        check(service.getCartSummary(buyer.id).size()==2,"Merge decimal cart weights");
        check(service.getCartTotal(buyer.id)==300,"Decimal cart total");
        check(service.getCartTotal(other.id)==100,"Separate buyer carts");
        check(rice.stock==100,"No stock reserved in cart");
        service.getCartSummary(buyer.id).get(0).setWeightKg(9);
        check(service.getCartTotal(buyer.id)==300,"Cart summary is a snapshot");
        reject(() -> manager.checkoutFromCart(buyer,service,"Address",PaymentMethod.CASH_ON_DELIVERY));
        check(rice.stock==100 && mango.stock==50 && manager.all().isEmpty() && service.getCartSummary(buyer.id).size()==2,"Fractional checkout rejected without mutation");
        service.updateItemWeight(buyer.id,102,2);
        check(service.getCartTotal(buyer.id)==390,"Update weight");
        check(service.removeItem(buyer.id,102) && !service.removeItem(buyer.id,102),"Remove item");
        service.addItem(buyer.id,102,2);
        mango.stock=1;
        reject(() -> manager.checkoutFromCart(buyer,service,"Address",PaymentMethod.CASH_ON_DELIVERY));
        check(rice.stock==100 && manager.all().isEmpty() && service.getCartTotal(buyer.id)==390,"Failed stock validation preserves cart");
        mango.stock=50; rice.price=55;
        reject(() -> manager.checkoutFromCart(buyer,service,"Address",PaymentMethod.CASH_ON_DELIVERY));
        service.updateItemWeight(buyer.id,101,3);
        check(service.getCartTotal(buyer.id)==405,"Refresh stale price");
        Order order = manager.checkoutFromCart(buyer,service,"Address",PaymentMethod.CASH_ON_DELIVERY);
        check(order.total()==405 && order.status==OrderStatus.PENDING,"New service checkout");
        check(rice.stock==97 && mango.stock==48,"Stock deducted");
        check(service.getCartSummary(buyer.id).isEmpty() && service.getCartTotal(other.id)==100,"Clear only checkout buyer cart");
        check(manager.getOrderDetails(buyer.id,order.id)==order,"Buyer order details");
        reject(() -> manager.getOrderDetails(other.id,order.id));
        reject(() -> manager.cancelOrder(other,order.id));
        manager.cancelOrder(buyer,order.id);
        check(order.status==OrderStatus.CANCELLED && rice.stock==100 && mango.stock==50,"Cancel and restore stock");
        reject(() -> manager.cancelOrder(buyer,order.id));
        service.updateItemWeight(other.id,101,2);
        Order second=manager.checkoutFromCart(other,service,"Address",PaymentMethod.GCASH);
        second.status=OrderStatus.CONFIRMED;
        reject(() -> manager.cancelOrder(other,second.id));
        check(rice.stock==98,"Confirmed order cannot restore stock");
        service.clearCart(other.id);
        check(service.getCartSummary(other.id).isEmpty(),"Clear cart");
        service.addItem(buyer.id,101,1);
        ShopCartService restored = new ShopCartService(lookup);
        restored.setBuyerCarts(service.getBuyerCarts());
        service.clearCart(buyer.id);
        check(restored.getCartTotal(buyer.id)==55,"Copy buyer carts");
        check(restored.getProductLookupMap().get(101)==rice,"Shared product lookup");
        reject(() -> restored.addItem(buyer.id,101,100));
        check(restored.getCartTotal(buyer.id)==55,"Rejected addition preserves cart");
    }
}
