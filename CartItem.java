public final class CartItem {
 private final int id; private final String seller, origin, name; private final double price; private double weight;
 public CartItem(int id,String seller,String origin,String name,double price,double weight){if(!Double.isFinite(price)||price<0)throw new IllegalArgumentException("Invalid price");this.id=id;this.seller=seller;this.origin=origin;this.name=name;this.price=price;setWeightKg(weight);}
 public int getProductID(){return id;} public String getSellerID(){return seller;} public String getOriginLocationID(){return origin;} public String getProductName(){return name;} public double getPricePerKilo(){return price;} public double getWeightKg(){return weight;} public double getLineTotal(){return price*weight;} public void setWeightKg(double w){if(!Double.isFinite(w)||w<=0)throw new IllegalArgumentException("Invalid weight");weight=w;}
}
