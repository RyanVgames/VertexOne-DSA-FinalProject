import java.util.*;
public final class ProductCateg {
 private static class Node {String key; CropListing value; Node left,right; int h=1; Node(String k,CropListing v){key=k;value=v;}}
 private Node root; private int count;
 private int h(Node n){return n==null?0:n.h;} private void fix(Node n){n.h=1+Math.max(h(n.left),h(n.right));}
 private Node right(Node n){Node x=n.left;n.left=x.right;x.right=n;fix(n);fix(x);return x;}
 private Node left(Node n){Node x=n.right;n.right=x.left;x.left=n;fix(n);fix(x);return x;}
 private Node balance(Node n){fix(n);int b=h(n.left)-h(n.right);if(b>1){if(h(n.left.left)<h(n.left.right))n.left=left(n.left);return right(n);}if(b< -1){if(h(n.right.right)<h(n.right.left))n.right=right(n.right);return left(n);}return n;}
 public void insert(String k,CropListing v){root=put(root,k,v);} private Node put(Node n,String k,CropListing v){if(n==null){count++;return new Node(k,v);}int c=k.compareTo(n.key);if(c<0)n.left=put(n.left,k,v);else if(c>0)n.right=put(n.right,k,v);else{n.value=v;return n;}return balance(n);}
 public boolean delete(String k){int old=count;root=remove(root,k);return old!=count;} private Node remove(Node n,String k){if(n==null)return null;int c=k.compareTo(n.key);if(c<0)n.left=remove(n.left,k);else if(c>0)n.right=remove(n.right,k);else{if(n.left==null||n.right==null){count--;return n.left==null?n.right:n.left;}Node x=n.right;while(x.left!=null)x=x.left;n.key=x.key;n.value=x.value;n.right=remove(n.right,x.key);}return balance(n);}
 public int size(){return count;} public int treeHeight(){return h(root);} public List<CropListing> getInOrder(){List<CropListing> a=new ArrayList<>();walk(root,a);return a;}private void walk(Node n,List<CropListing>a){if(n!=null){walk(n.left,a);a.add(n.value);walk(n.right,a);}}
}
