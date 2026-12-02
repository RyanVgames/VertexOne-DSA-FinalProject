import java.util.*;
/** Maps market codes to shared inventory IDs; fractional stock is retained separately. */
public final class MarketBridge {
 private final ProductManager products; private int nextId=1000;
 private final Map<String,Integer> ids=new LinkedHashMap<>();
 private final Map<String,CropListing> metadata=new LinkedHashMap<>();
 private final Map<String,Double> fractions=new HashMap<>();
 public MarketBridge(ProductManager products){this.products=products;}
 public void save(CropListing c){
  if(!Double.isFinite(c.availableKg)||c.availableKg<0||c.availableKg>Integer.MAX_VALUE||!Double.isFinite(c.pricePerKg)||c.pricePerKg<0)throw new IllegalArgumentException("Invalid price or stock.");
  Integer id=ids.get(c.cropId); Product p=id==null?null:products.find(id);
  String category=c.cropName.substring(1,c.cropName.indexOf("] ")); String name=c.cropName.substring(c.cropName.indexOf("] ")+2);
  if(p==null){while(products.find(nextId)!=null)nextId++;int n=nextId++;p=new Product(n,name,category,c.pricePerKg,1,(int)c.availableKg,c.farmerName);products.add(p);ids.put(c.cropId,n);}
  else {if(!p.farmerId.equals(c.farmerName))throw new IllegalArgumentException("Seller cannot be changed after creation.");p.name=name;p.category=category;p.price=c.pricePerKg;p.stock=(int)c.availableKg;}
  metadata.put(c.cropId,c);fractions.put(c.cropId,c.availableKg-(int)c.availableKg);
 }
 public boolean delete(String code){Integer id=ids.get(code);if(id==null||products.find(id)==null)return false;products.delete(id);ids.remove(code);metadata.remove(code);fractions.remove(code);return true;}
 public ProductCateg snapshot(){ProductCateg tree=new ProductCateg();for(String code:ids.keySet()){Product p=products.find(ids.get(code));if(p==null)continue;CropListing m=metadata.get(code);tree.insert(code,new CropListing(code,"["+p.category+"] "+p.name,p.farmerId,m.originLocation,p.price,p.stock+fractions.get(code)));}return tree;}
}
