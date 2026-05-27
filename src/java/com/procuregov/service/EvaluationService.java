package com.procuregov.service;

import com.procuregov.beans.BidBean;
import com.procuregov.beans.EvaluationScoreBean;

import java.util.List;
import java.util.logging.Logger;

/**
 * EvaluationService — Dedicated service class containing all bid evaluation score calculations.
 * The exam specification mandates that ALL score calculations reside here, NOT in Servlets or JSPs.
 *
 * Weighted scoring model:
 *   Price Score      = (Lowest Bid Amount / This Bid Amount) × 100   → weight 40%
 *   Technical Score  = Entered by evaluator (0–100)                  → weight 35%
 *   Delivery Score   = (Shortest Timeline / This Bid's Timeline) × 100 → weight 25%
 *   Weighted Total   = (Price × 0.40) + (Technical × 0.35) + (Delivery × 0.25)
 *
 * @author Mosito Qhasho (2333952)
 */
public class EvaluationService {

    private static final Logger LOGGER = Logger.getLogger(EvaluationService.class.getName());

    /** Price score weight as per specification. */
    public static final double PRICE_WEIGHT    = 0.40;

    /** Technical compliance score weight as per specification. */
    public static final double TECHNICAL_WEIGHT = 0.35;

    /** Delivery timeline score weight as per specification. */
    public static final double DELIVERY_WEIGHT  = 0.25;

    /**
     * Calculates the Price Score for a single bid relative to all bids in the tender.
     * Formula: (Lowest Bid Amount / This Bid Amount) × 100
     * The evaluator does NOT enter this — it is computed automatically.
     *
     * @param thisBidAmount the bid amount for the bid being scored
     * @param lowestBidAmount the lowest bid amount across all bids for this tender
     * @return the price score (0–100)
     */
    public double calculatePriceScore(double thisBidAmount, double lowestBidAmount) {
        if (thisBidAmount <= 0) return 0;
        return (lowestBidAmount / thisBidAmount) * 100.0;
    }

    /**
     * Calculates the Delivery Timeline Score for a single bid.
     * Formula: (Shortest Proposed Timeline / This Bid's Timeline) × 100
     * The evaluator does NOT enter this — it is computed automatically.
     *
     * @param thisBidDays     delivery days proposed by this bid
     * @param shortestDays    shortest delivery days across all bids for this tender
     * @return the delivery score (0–100)
     */
    public double calculateDeliveryScore(int thisBidDays, int shortestDays) {
        if (thisBidDays <= 0) return 0;
        return ((double) shortestDays / thisBidDays) * 100.0;
    }

    /**
     * Calculates the Weighted Total Score for a bid using all three criteria.
     * Formula: (Price × 0.40) + (Technical × 0.35) + (Delivery × 0.25)
     *
     * @param priceScore      the computed price score (0–100)
     * @param technicalScore  the evaluator-entered technical compliance score (0–100)
     * @param deliveryScore   the computed delivery score (0–100)
     * @return the weighted total score (0–100)
     */
    public double calculateWeightedTotal(double priceScore, double technicalScore, double deliveryScore) {
        return (priceScore * PRICE_WEIGHT)
             + (technicalScore * TECHNICAL_WEIGHT)
             + (deliveryScore * DELIVERY_WEIGHT);
    }

    /**
     * Finds the lowest bid amount from a list of bids.
     *
     * @param bids list of BidBeans for the tender
     * @return the minimum bid amount as a double
     */
    public double findLowestBidAmount(List<BidBean> bids) {
        return bids.stream()
                   .mapToDouble(b -> b.getBidAmount().doubleValue())
                   .min()
                   .orElse(1.0);
    }

    /**
     * Finds the shortest delivery timeline from a list of bids.
     *
     * @param bids list of BidBeans for the tender
     * @return the minimum delivery days as an int
     */
    public int findShortestDelivery(List<BidBean> bids) {
        return bids.stream()
                   .mapToInt(BidBean::getDeliveryDays)
                   .min()
                   .orElse(1);
    }

    /**
     * Builds a fully populated EvaluationScoreBean for a given bid,
     * computing automatic scores and combining with the evaluator's technical score.
     *
     * @param bid              the bid being scored
     * @param allBids          all bids for this tender (needed for relative score calculations)
     * @param evaluatorId      the evaluator's user ID
     * @param technicalScore   the evaluator-entered technical compliance score (0–100)
     * @return a ready-to-persist EvaluationScoreBean
     */
    public EvaluationScoreBean buildScoreBean(BidBean bid, List<BidBean> allBids,
                                               int evaluatorId, double technicalScore) {
        double lowestAmount   = findLowestBidAmount(allBids);
        int    shortestDays   = findShortestDelivery(allBids);

        double priceScore    = calculatePriceScore(bid.getBidAmount().doubleValue(), lowestAmount);
        double deliveryScore = calculateDeliveryScore(bid.getDeliveryDays(), shortestDays);
        double weightedTotal = calculateWeightedTotal(priceScore, technicalScore, deliveryScore);

        EvaluationScoreBean score = new EvaluationScoreBean();
        score.setBidId(bid.getBidId());
        score.setEvaluatorId(evaluatorId);
        score.setPriceScore(priceScore);
        score.setTechnicalScore(technicalScore);
        score.setDeliveryScore(deliveryScore);
        score.setWeightedTotal(weightedTotal);

        LOGGER.fine(String.format(
            "Scored bid=%d: price=%.2f tech=%.2f delivery=%.2f total=%.2f",
            bid.getBidId(), priceScore, technicalScore, deliveryScore, weightedTotal));

        return score;
    }
}
