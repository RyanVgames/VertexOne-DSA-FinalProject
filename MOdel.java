


import java.util.*;
import java.time.*;

    enum Role {
        ADMIN, FARMER, BUYER ,DISTRIBUTOR, SUPPLIER
    }

    enum OrderStatus {
        PENDING, CONFIRMED, IN_TRANSIT, DELIVERED, CANCELLED
    }

    enum PaymentMethod {
        CASH_ON_DELIVERY, GCASH, BANK_TRANSFER
    }

    enum PaymentStatus {
        UNPAID, PAID, REFUNDED
    }

    enum DeliveryStatus {
        PROCESSING, PREPARING, SHIPPED, DELIVERED
    }

    final class User {
        final String id;
        final String username;
        Role role;
        String passwordHash;
        String email;
        String phone;
        String address;

        User(String id, String username, Role role, String passwordHash) {
            this.id = id;
            this.username = username;
            this.role = role;
            this.passwordHash = passwordHash;
        }
    }


    final class Farm {
        final String id;
        final String farmerId;
        String farmName;
        String location;
        String description;

        Farm(String id, String farmerId, String farmName,
             String location, String description) {
            this.id = id;
            this.farmerId = farmerId;
            this.farmName = farmName;
            this.location = location;
            this.description = description;
        }
    }


    final class Product {
        final int id;
        String name;
        String category;
        String description;
        String unit;
        double price;
        double weightKg;
        int stock;
        int minimumOrder;
        LocalDate harvestDate;
        LocalDate expirationDate;
        final String farmerId;

        Product(int id, String name, String category, double price,
                double weightKg, int stock, String farmerId) {
            this.id = id;
            this.name = name;
            this.category = category;
            this.price = price;
            this.weightKg = weightKg;
            this.stock = stock;
            this.farmerId = farmerId;
            this.minimumOrder = 1;
            this.unit = "kg";
        }

        boolean isAvailable() {
            return stock >= minimumOrder;
        }

        boolean hasEnoughStock(int quantity) {
            return quantity > 0 && stock >= quantity;
        }

        void updateStock(int quantity) {
            if (quantity <= 0 || quantity > stock) {
                throw new IllegalArgumentException("Invalid stock quantity.");
            }
            stock -= quantity;
        }

        void restock(int quantity) {
            if (quantity <= 0) {
                throw new IllegalArgumentException("Invalid restock quantity.");
            }
            stock += quantity;
        }
    }


    final class OrderItem {
        final int productId;
        final String productName;
        final String farmerId;
        final int quantity;
        final double unitPrice;

        OrderItem(int productId, String productName, String farmerId,
                  int quantity, double unitPrice) {
            this.productId = productId;
            this.productName = productName;
            this.farmerId = farmerId;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
        }

        double subtotal() {
            return quantity * unitPrice;
        }
    }

    final class Order {
        final int id;
        final String buyerId;
        final long createdAt;

        OrderStatus status;
        PaymentMethod paymentMethod;
        PaymentStatus paymentStatus;

        String deliveryAddress;
        String trackingNumber;
        String orderNotes;

        double deliveryFee;

        final List<OrderItem> items = new ArrayList<>();

        Order(int id, String buyerId, long createdAt, OrderStatus status) {
            this.id = id;
            this.buyerId = buyerId;
            this.createdAt = createdAt;
            this.status = status;

            this.paymentStatus = PaymentStatus.UNPAID;
            this.deliveryFee = 0;
        }

        double subtotal() {
            double sum = 0;

            for (OrderItem item : items) {
                sum += item.subtotal();
            }

            return sum;
        }

        double total() {
            return subtotal() + deliveryFee;
        }

        boolean involvesFarmer(String farmerId) {
            for (OrderItem item : items) {
                if (item.farmerId.equals(farmerId)) {
                    return true;
                }
            }
            return false;
        }
    }


    final class Delivery {
        final String deliveryId;
        final int orderId;

        String courierName;
        String trackingNumber;
        String deliveryAddress;
        DeliveryStatus status;

        LocalDate estimatedArrival;

        Delivery(String deliveryId, int orderId,
                 String deliveryAddress) {
            this.deliveryId = deliveryId;
            this.orderId = orderId;
            this.deliveryAddress = deliveryAddress;
            this.status = DeliveryStatus.PROCESSING;
        }
    }


    final class Review {
        final String reviewId;
        final String buyerId;
        final int productId;

        int rating;
        String comment;
        LocalDate reviewDate;

        Review(String reviewId, String buyerId, int productId,
               int rating, String comment) {

            if (rating < 1 || rating > 5) {
                throw new IllegalArgumentException(
                        "Rating must be between 1 and 5."
                );
            }

            this.reviewId = reviewId;
            this.buyerId = buyerId;
            this.productId = productId;
            this.rating = rating;
            this.comment = comment;
            this.reviewDate = LocalDate.now();
        }
    }

    final class WishlistItem {
        final String buyerId;
        final int productId;
        final LocalDate dateAdded;

        WishlistItem(String buyerId, int productId) {
            this.buyerId = buyerId;
            this.productId = productId;
            this.dateAdded = LocalDate.now();
        }
    }
final class Distributor {

    final String id;
    final String userId;

    String businessName;
    String contactPerson;
    String email;
    String phone;

    String description;
    Location location;

    boolean isVerified;
    boolean isActive;

    Distributor(String id, String userId,
                String businessName, String contactPerson,
                String email, String phone,
                Location location) {

        this.id = id;
        this.userId = userId;
        this.businessName = businessName;
        this.contactPerson = contactPerson;
        this.email = email;
        this.phone = phone;
        this.location = location;

        this.isVerified = false;
        this.isActive = true;
    }

    void verifyDistributor() {
        isVerified = true;
    }

    void deactivate() {
        isActive = false;
    }

    void activate() {
        isActive = true;
    }
}
final class Location {

    final String id;

    String region;
    String province;
    String city;
    String barangay;
    String street;
    String postalCode;

    double latitude;
    double longitude;

    Location(String id, String region, String province,
             String city, String barangay,
             String street, String postalCode) {

        this.id = id;
        this.region = region;
        this.province = province;
        this.city = city;
        this.barangay = barangay;
        this.street = street;
        this.postalCode = postalCode;
    }

    void setCoordinates(double latitude, double longitude) {
        this.latitude = latitude;
        this.longitude = longitude;
    }

    String getFullAddress() {
        return street + ", " + barangay + ", "
                + city + ", " + province + ", "
                + region + " " + postalCode;
    }
}

