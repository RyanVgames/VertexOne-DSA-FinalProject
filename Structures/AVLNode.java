package Structures;

import Models.Product;

public class AVLNode {
    private Product data;
    private int height;
    private AVLNode left;
    private AVLNode right;

    public AVLNode(Product data) {
        this.data = data;
        this.height = 1;
        this.left = null;
        this.right = null;
    }

    public Product getData() {
        return data;
    }

    public void setData(Product data) {
        this.data = data;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public AVLNode getLeft() {
        return left;
    }

    public void setLeft(AVLNode left) {
        this.left = left;
    }

    public AVLNode getRight() {
        return right;
    }

    public void setRight(AVLNode right) {
        this.right = right;
    }

    public int getBalanceFactor() {
        int leftHeight = (left == null) ? 0 : left.getHeight();
        int rightHeight = (right == null) ? 0 : right.getHeight();
        return leftHeight - rightHeight;
    }
}