import java.io.*;
import java.nio.charset.StandardCharsets;

public class Bot {

    // ===== Configuration / constants =====
    private static final int DEFAULT_BUDGET = 10_000_000;
    private static final String CATEGORY = "Video Games";

    private static final int BASE_START_BID = 5;
    private static final int BASE_MAX_BID = 50;

    private static final int MATCH_CATEGORY_START_BID = 20;
    private static final int MATCH_CATEGORY_MAX_BID = 150;

    private static final int MATCH_INTERESTS_START_BID = 10;
    private static final int MATCH_INTERESTS_MAX_BID = 50;

    private static final int HIGH_VIEWCOUNT_THRESHOLD = 10_000;
    private static final int HIGH_VIEWCOUNT_BID_BONUS = 5;

    private static final int HIGH_COMMENTCOUNT_THRESHOLD = 10_000;
    private static final int HIGH_COMMENTCOUNT_BID_BONUS = 5;

    private static final int SUBSCRIBED_BONUS = 50;

    public static void main(String[] args) throws Exception {

        BufferedReader in = new BufferedReader(
                new InputStreamReader(System.in, StandardCharsets.ISO_8859_1));

        int budget = args.length > 0 ? Integer.parseInt(args[0]) : DEFAULT_BUDGET;

        System.out.println(CATEGORY);

        String line;

        while (budget > 0 && (line = in.readLine()) != null) {

            line = line.trim();
            if (line.startsWith("S ")) continue;

            int startBid = BASE_START_BID;
            int maxBid = BASE_MAX_BID;


            if (line.contains("viewer.subscribed=Y")) {
                startBid += SUBSCRIBED_BONUS;
            }
            // Increase bid if video category matches
            if (line.contains("video.category=" + CATEGORY)) {
                startBid = MATCH_CATEGORY_START_BID;
                maxBid = MATCH_CATEGORY_MAX_BID;
            }

            // Increase bid if viewer has matching interests
            if (line.contains("viewer.interests=" + CATEGORY)) {
                startBid += MATCH_INTERESTS_START_BID;
                maxBid += MATCH_INTERESTS_MAX_BID;
            }

            // Use view count info intelligently
            if (line.contains("video.viewCount=")) {
                String[] parts = line.split("video.viewCount=");
                if (parts.length > 1) {
                    String countStr = parts[1].split(",")[0].trim();
                    try {
                        int views = Integer.parseInt(countStr);
                        if (views > HIGH_VIEWCOUNT_THRESHOLD && budget > DEFAULT_BUDGET / 2)
                            startBid += HIGH_VIEWCOUNT_BID_BONUS;
                    } catch (NumberFormatException ignored) {}
                }
            }

            // Use comment count info intelligently
            if (line.contains("video.commentCount=")) {
                String[] parts = line.split("video.commentCount=");
                if (parts.length > 1) {
                    String countStr = parts[1].split(",")[0].trim();
                    try {
                        int comments = Integer.parseInt(countStr);
                        if (comments > HIGH_COMMENTCOUNT_THRESHOLD && budget > DEFAULT_BUDGET / 2)
                            startBid += HIGH_COMMENTCOUNT_BID_BONUS;
                    } catch (NumberFormatException ignored) {}
                }
            }

            // Scale bids based on remaining budget
            double budgetRatio = Math.sqrt(budget / (double) DEFAULT_BUDGET);
            startBid = (int)(startBid * budgetRatio);
            maxBid = (int)(maxBid * budgetRatio);

            startBid = Math.max(1, Math.min(startBid, budget));
            maxBid = Math.max(startBid, Math.min(maxBid, budget));

            // Randomized bid in the range
            int bid = startBid + (int)(Math.random() * (maxBid - startBid + 1));
            System.out.println(startBid + " " + bid);

            String result = in.readLine();
            if (result != null && result.startsWith("W ")) {
                int spent = Integer.parseInt(result.substring(2).trim());
                budget -= spent;
            }
        }

        System.err.println("Bot finished with budget: " + budget);
    }
}