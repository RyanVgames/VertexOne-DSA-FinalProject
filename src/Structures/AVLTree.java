package Structures;

import Models.Product;
import java.util.ArrayList;
import java.util.List;

public class AVLTree {
    private AVLNode root;
    private int size;

    public AVLTree() {
        this.root = null;
        this.size = 0;
    }

    public AVLNode getRoot() {
        return root;
    }

    public void setRoot(AVLNode root) {
        this.root = root;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public void updateHeight(AVLNode node) {
        if (node == null) return;
        int leftH = (node.getLeft() == null) ? 0 : node.getLeft().getHeight();
        int rightH = (node.getRight() == null) ? 0 : node.getRight().getHeight();
        node.setHeight(1 + Math.max(leftH, rightH));
    }

    public AVLNode rotateRight(AVLNode y) {
        AVLNode x = y.getLeft();
        AVLNode t2 = x.getRight();

        x.setRight(y);
        y.setLeft(t2);

        updateHeight(y);
        updateHeight(x);
        return x;
    }

    public AVLNode rotateLeft(AVLNode x) {
        AVLNode y = x.getRight();
        AVLNode t2 = y.getLeft();

        y.setLeft(x);
        x.setRight(t2);

        updateHeight(x);
        updateHeight(y);
        return y;
    }

    public AVLNode rotateLeftRight(AVLNode node) {
        node.setLeft(rotateLeft(node.getLeft()));
        return rotateRight(node);
    }

    public AVLNode rotateRightLeft(AVLNode node) {
        node.setRight(rotateRight(node.getRight()));
        return rotateLeft(node);
    }

    private AVLNode rebalance(AVLNode node) {
        if (node == null) return null;
        int bf = node.getBalanceFactor();

        if (bf > 1) {
            if (node.getLeft().getBalanceFactor() < 0) {
                return rotateLeftRight(node);
            }
            return rotateRight(node);
        }

        if (bf < -1) {
            if (node.getRight().getBalanceFactor() > 0) {
                return rotateRightLeft(node);
            }
            return rotateLeft(node);
        }

        return node;
    }

    public void insert(Product product) {
        if (product == null || product.getProductID() == null) {
            throw new IllegalArgumentException("Product and productID cannot be null");
        }
        root = insertRec(root, product);
    }

    private AVLNode insertRec(AVLNode node, Product product) {
        if (node == null) {
            size++;
            return new AVLNode(product);
        }

        int cmp = product.compareTo(node.getData());
        if (cmp < 0) {
            node.setLeft(insertRec(node.getLeft(), product));
        } else if (cmp > 0) {
            node.setRight(insertRec(node.getRight(), product));
        } else {
            node.setData(product);
            return node;
        }

        updateHeight(node);
        return rebalance(node);
    }

    public boolean delete(String productID) {
        if (productID == null) return false;
        int before = size;
        root = deleteRec(root, productID);
        return size < before;
    }

    private AVLNode deleteRec(AVLNode node, String productID) {
        if (node == null) return null;

        int cmp = productID.compareTo(node.getData().getProductID());
        if (cmp < 0) {
            node.setLeft(deleteRec(node.getLeft(), productID));
        } else if (cmp > 0) {
            node.setRight(deleteRec(node.getRight(), productID));
        } else {
            if (node.getLeft() == null || node.getRight() == null) {
                size--;
                node = (node.getLeft() != null) ? node.getLeft() : node.getRight();
            } else {
                AVLNode successor = getMinNode(node.getRight());
                node.setData(successor.getData());
                node.setRight(deleteRec(node.getRight(), successor.getData().getProductID()));
            }
        }

        if (node == null) return null;
        updateHeight(node);
        return rebalance(node);
    }

    private AVLNode getMinNode(AVLNode node) {
        AVLNode current = node;
        while (current.getLeft() != null) {
            current = current.getLeft();
        }
        return current;
    }

    public Product search(String productID) {
        if (productID == null) return null;
        AVLNode current = root;
        while (current != null) {
            int cmp = productID.compareTo(current.getData().getProductID());
            if (cmp == 0) {
                return current.getData();
            } else if (cmp < 0) {
                current = current.getLeft();
            } else {
                current = current.getRight();
            }
        }
        return null;
    }

    public List<Product> rangeQuery(double minPrice, double maxPrice) {
        List<Product> result = new ArrayList<>();
        rangeQueryRec(root, minPrice, maxPrice, result);
        return result;
    }

    private void rangeQueryRec(AVLNode node, double minPrice, double maxPrice, List<Product> result) {
        if (node == null) return;
        rangeQueryRec(node.getLeft(), minPrice, maxPrice, result);
        double price = node.getData().getPricePerKilo();
        if (price >= minPrice && price <= maxPrice) {
            result.add(node.getData());
        }
        rangeQueryRec(node.getRight(), minPrice, maxPrice, result);
    }

    public List<Product> inOrderTraversal() {
        List<Product> list = new ArrayList<>(size);
        inOrderRec(root, list);
        return list;
    }

    private void inOrderRec(AVLNode node, List<Product> list) {
        if (node == null) return;
        inOrderRec(node.getLeft(), list);
        list.add(node.getData());
        inOrderRec(node.getRight(), list);
    }
}
