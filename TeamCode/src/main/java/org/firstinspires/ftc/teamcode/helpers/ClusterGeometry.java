package org.firstinspires.ftc.teamcode.helpers;

public class ClusterGeometry {
    public static final int RED_FAR = 0, RED_AUDIENCE = 1, BLUE_AUDIENCE = 2, BLUE_FAR = 3;
    public static final double[] PER_TAG_OFFSETS_IN = {-6.5, -2.75, 2.75, 6.5};

    /**
     * Fetches cluster ID for a specific April Tag.
     * @param tag the ID of the provided tag.
     * @return Cluster ID
     */
    public static int clusterOf(int tag){
        return (tag-30)/4;
    }

    /**
     * Fetches relative offset of a tag in its cluster.
     * @param tag the ID of the provided tag.
     * @return Tag offset (in.)
     */
    public static double offsetOf(int tag){
        return PER_TAG_OFFSETS_IN[(tag - 30)%4];
    }

    /**
     * Uses linear regression to estimate the center point of a list of tags.
     * @param tags List of tag IDs
     * @param txs List of tag tx values
     * @param n Number of tags used
     * @return centerTx
     */
    public static double centerTx(int[] tags, double[] txs, int n){
        if(n < 2) return Double.NaN;
        double offsetSum = 0,txSum = 0, sxy = 0, sxx = 0;

        //xM = mean of offsets
        for(int i = 0; i < n; i++){
            offsetSum += offsetOf(tags[i]);
            txSum+=txs[i];
        }
        double xM = offsetSum / n;
        double yM = txSum / n;

        for(int i = 0; i < n; i++){
            double dx = offsetOf(tags[i]) - xM;
            double dy = txs[i] - yM;
            sxy += dx*dy;
            sxx += dx*dx;
        }
        if(sxx==0) return Double.NaN;

        return yM - (sxy / sxx) * xM;
    }
}
