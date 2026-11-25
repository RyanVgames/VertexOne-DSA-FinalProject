package agrLink;

import java.util.ArrayList;
import java.util.List;

public class ProductCateg {

    public static class Node {
        public String key;
        public CropListing crop;
        public Node left;
        public Node right;
        public int height;

        public Node(String key, CropListing crop) {
            this.key = key;
            this.crop = crop;
            this.height = 1;
        }
    }

    private Node root;
    private int totalNodes;

    public int size() {
        return totalNodes;
    }

    public int treeHeight() {
        return height(root);
    }

    private int height(Node n) {
        return n == null ? 0 : n.height;
    }

    private void updateHeight(Node n) {
        if (n != null) {
            n.height = 1 + Math.max(height(n.left), height(n.right));
        }
    }

    private int balanceFactor(Node n) {
        return n == null ? 0 : height(n.left) - height(n.right);
    }

    private Node rotateRight(Node y) {
        Node x = y.left;
        Node t2 = x.right;

        x.right = y;
        y.left = t2;

        updateHeight(y);
        updateHeight(x);
        return x;
    }

    private Node rotateLeft(Node x) {
        Node y = x.right;
        Node t2 = y.left;

        y.left = x;
        x.right = t2;

        updateHeight(x);
        updateHeight(y);
        return y;
    }

    private Node rebalance(Node n) {
        int bf = balanceFactor(n);

        if (bf > 1) {
            if (balanceFactor(n.left) < 0) {
                n.left = rotateLeft(n.left);
            }
            return rotateRight(n);
        }

        if (bf < -1) {
            if (balanceFactor(n.right) > 0) {
                n.right = rotateRight(n.right);
            }
            return rotateLeft(n);
        }

        return n;
    }

    public void insert(String key, CropListing crop) {
        root = insertRec(root, key, crop);
    }

    private Node insertRec(Node n, String key, CropListing crop) {
        if (n == null) {
            totalNodes++;
            return new Node(key, crop);
        }

        int cmp = key.compareTo(n.key);
        if (cmp < 0) {
            n.left = insertRec(n.left, key, crop);
        } else if (cmp > 0) {
            n.right = insertRec(n.right, key, crop);
        } else {
            n.crop = crop;
            return n;
        }

        updateHeight(n);
        return rebalance(n);
    }

    public CropListing search(String key) {
        Node curr = root;
        while (curr != null) {
            int cmp = key.compareTo(curr.key);
            if (cmp == 0) {
                return curr.crop;
            }
            curr = (cmp < 0) ? curr.left : curr.right;
        }
        return null;
    }

    public boolean delete(String key) {
        int before = totalNodes;
        root = deleteRec(root, key);
        return totalNodes < before;
    }

    private Node deleteRec(Node n, String key) {
        if (n == null) {
            return null;
        }

        int cmp = key.compareTo(n.key);
        if (cmp < 0) {
            n.left = deleteRec(n.left, key);
        } else if (cmp > 0) {
            n.right = deleteRec(n.right, key);
        } else {
            if (n.left == null || n.right == null) {
                totalNodes--;
                n = (n.left != null) ? n.left : n.right;
            } else {
                Node succ = minNode(n.right);
                n.key = succ.key;
                n.crop = succ.crop;
                n.right = deleteRec(n.right, succ.key);
            }
        }

        if (n == null) {
            return null;
        }
        updateHeight(n);
        return rebalance(n);
    }

    private Node minNode(Node n) {
        while (n.left != null) {
            n = n.left;
        }
        return n;
    }

    public List<CropListing> getInOrder() {
        List<CropListing> list = new ArrayList<>();
        inOrderRec(root, list);
        return list;
    }

    private void inOrderRec(Node n, List<CropListing> list) {
        if (n == null) {
            return;
        }
        inOrderRec(n.left, list);
        list.add(n.crop);
        inOrderRec(n.right, list);
    }

    public String asciiTree() {
        if (root == null) {
            return "(empty AVL tree)";
        }
        StringBuilder sb = new StringBuilder();
        asciiRec(root, "", true, sb);
        return sb.toString();
    }

    private void asciiRec(Node n, String indent, boolean last, StringBuilder sb) {
        if (n == null) {
            return;
        }
        sb.append(indent)
                .append(last ? "\\-- " : "|-- ")
                .append(n.key)
                .append(" [h=").append(n.height)
                .append(", bf=").append(balanceFactor(n)).append("]\n");

        String next = indent + (last ? "    " : "|   ");
        if (n.left != null && n.right != null) {
            asciiRec(n.left, next, false, sb);
            asciiRec(n.right, next, true, sb);
        } else if (n.left != null) {
            asciiRec(n.left, next, true, sb);
        } else if (n.right != null) {
            asciiRec(n.right, next, true, sb);
        }
    }
}
