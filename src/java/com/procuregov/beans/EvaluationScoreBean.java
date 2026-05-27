package com.procuregov.beans;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * EvaluationScoreBean — JavaBean representing a single evaluator's score for a bid.
 * Stored per evaluator per bid in the evaluation_scores table.
 *
 * @author Mosito Qhasho (2333952)
 */
public class EvaluationScoreBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private int scoreId;
    private int bidId;
    private int evaluatorId;
    private String evaluatorName;   // joined
    private double priceScore;      // auto-calculated
    private double technicalScore;  // entered by evaluator (0-100)
    private double deliveryScore;   // auto-calculated
    private double weightedTotal;   // (price*0.40)+(technical*0.35)+(delivery*0.25)
    private LocalDateTime scoredAt;

    /** Default no-arg constructor required by JavaBean spec. */
    public EvaluationScoreBean() {}

    public int getScoreId() { return scoreId; }
    public void setScoreId(int scoreId) { this.scoreId = scoreId; }

    public int getBidId() { return bidId; }
    public void setBidId(int bidId) { this.bidId = bidId; }

    public int getEvaluatorId() { return evaluatorId; }
    public void setEvaluatorId(int evaluatorId) { this.evaluatorId = evaluatorId; }

    public String getEvaluatorName() { return evaluatorName; }
    public void setEvaluatorName(String evaluatorName) { this.evaluatorName = evaluatorName; }

    public double getPriceScore() { return priceScore; }
    public void setPriceScore(double priceScore) { this.priceScore = priceScore; }

    public double getTechnicalScore() { return technicalScore; }
    public void setTechnicalScore(double technicalScore) { this.technicalScore = technicalScore; }

    public double getDeliveryScore() { return deliveryScore; }
    public void setDeliveryScore(double deliveryScore) { this.deliveryScore = deliveryScore; }

    public double getWeightedTotal() { return weightedTotal; }
    public void setWeightedTotal(double weightedTotal) { this.weightedTotal = weightedTotal; }

    public LocalDateTime getScoredAt() { return scoredAt; }
    public void setScoredAt(LocalDateTime scoredAt) { this.scoredAt = scoredAt; }
}
