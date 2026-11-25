import java.time.LocalDate;
public final class Review {
    public final String reviewId, buyerId;
    public final int productId;
    public int rating;
    public String comment;
    public LocalDate reviewDate;
    public Review(String reviewId, String buyerId, int productId, int rating, String comment) {
        if (rating < 1 || rating > 5) throw new IllegalArgumentException("Rating must be between 1 and 5.");
        this.reviewId=reviewId; this.buyerId=buyerId; this.productId=productId;
        this.rating=rating; this.comment=comment; this.reviewDate=LocalDate.now();
    }
}
