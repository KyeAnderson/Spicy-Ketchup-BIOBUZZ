package org.firstinspires.ftc.teamcode.mechanism;


import com.bylazar.telemetry.TelemetryManager;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.helpers.ClusterGeometry;
import org.firstinspires.ftc.teamcode.helpers.Globals;
import org.firstinspires.ftc.teamcode.helpers.HardwareConstants;

public class Vision extends Mechanism {
    public enum LimelightBirdieState { // servo for limelight tilt, colton said 'birdie' for the name 👍
        BASKET(0.405),
        SEEK(0.7),
        INTERIOR(1);
        final double pos;
        LimelightBirdieState(double pos) {
            this.pos = pos;
        }
    }
    public enum HiveTipState {
        UPWARDS, // can score
        DOWNWARDS // no score
    }
    private HiveTipState hiveState = HiveTipState.DOWNWARDS;
    private int hiveFrames = 0;
    int TAG_PIPELINE = 0;
    public int RED_PIPELINE = 1;
    public int BLUE_PIPELINE = 2;
    private LimelightBirdieState lbs;
    private Servo birdie;
    private Limelight3A limelight;
    private Servo underLight; // Lights are treated as servos
    private LLResult result;
    private int targetCluster;
    private double centerTx = Double.NaN;
    private int tagsUsed = 0;
    private final int[] ids = new int[16];
    private final double[] txs = new double[16];
    private boolean newFrame = false;
    private double lastFrame = -1;
    public Vision(Robot robot){
        super(robot);
        limelight = hardwareMap.tryGet(Limelight3A.class, HardwareConstants.VISION_LIMELIGHT.getId());
        birdie = hardwareMap.get(Servo.class, HardwareConstants.BIRDIE_SERVO.getId());
        underLight = hardwareMap.get(Servo.class, HardwareConstants.UNDER_LIGHT.getId());
        underLight.setPosition(1);
        if(limelight!=null) {
            limelight.setPollRateHz(100);
            limelight.pipelineSwitch(TAG_PIPELINE);
            limelight.start();
        }
        lbs = LimelightBirdieState.BASKET;
        displayTelemetry("Connected", () ->(limelight != null && limelight.isConnected()));
        displayTelemetry("Valid result", this::hasResult);
        displayTelemetry("Tags seen", () -> hasResult() ? result.getFiducialResults().size() : 0);
        displayTelemetry("tagsUsed:", ()->tagsUsed);
        displayTelemetry("centerTx:", ()->centerTx);
    }
    public void setBirdieState(LimelightBirdieState lbs) {
        this.lbs = lbs;
    }
    public LimelightBirdieState getBirdieState() {
        return lbs;
    }
    public void updateLimelightBirdie() {
        if(birdie.getPosition() != lbs.pos) birdie.setPosition(lbs.pos);
    }
    public boolean hasResult(){
        return result != null && result.isValid();
    }
    @Override
    public void loop() {
        //establish center as nothing, establish no tags used
        updateLimelightBirdie();
        centerTx = Double.NaN;
        tagsUsed = 0;
        newFrame = false;
        if(limelight==null) return;
        result = limelight.getLatestResult();
        if(!hasResult()) {
            hiveFrames = 0;
            hiveState = HiveTipState.DOWNWARDS;
            return;
        } //reset stable frames


        //fetch latest result

         //if no result, continue
        double curr = result.getTimestamp();
        newFrame = curr != lastFrame;
        lastFrame = curr;
        updateHiveState(); //loop for UPWARDS notation for auto

        //get assigned clusters (cluster ids, listed above)
        int clusterA = Globals.redAlliance ? ClusterGeometry.RED_FAR : ClusterGeometry.BLUE_AUDIENCE;
        int clusterB = clusterA + 1;
        int countA = 0 , countB = 0; //number of tags per identified cluster seen
        //loop through each tag in seen results
        for(LLResultTypes.FiducialResult tag : result.getFiducialResults()){
            int c = ClusterGeometry.clusterOf(tag.getFiducialId());
            if(c==clusterA) countA++;
            else if(c==clusterB) countB++;
        }
        targetCluster = (countA >= countB)? clusterA : clusterB; //sets the target cluster based on the highest tags located
        //placing allowed ids and txs in indexes
        for(LLResultTypes.FiducialResult tag : result.getFiducialResults()){
            int id = tag.getFiducialId(); //get ids per tag
            if(ClusterGeometry.clusterOf(id) != targetCluster) continue; //if id is not in the targetted cluster, ignore it
            if(tagsUsed == ids.length) break; //if more tags are seen than allowed, stop

            ids[tagsUsed] = id; //assign tag id in index
            txs[tagsUsed] = tag.getTargetXDegrees(); //assign its tx in index
            tagsUsed++;
        }

        centerTx = ClusterGeometry.centerTx(ids, txs, tagsUsed); //calculate centerTx based on given tags (min 2)

    }
    public HiveTipState getHiveState() {return hiveState;}
    public void updateHiveState(){
        if(!newFrame) return; //if it's an old frame just skip
        int tags = 0;
        int clusterA = Globals.redAlliance ? ClusterGeometry.RED_FAR : ClusterGeometry.BLUE_AUDIENCE;
        int clusterB = clusterA + 1;

        //for every tag seen, if at least 2 alliance tags of the same cluster are seen, count it as a stable frame
        for(LLResultTypes.FiducialResult tag : result.getFiducialResults()){
            int clus = ClusterGeometry.clusterOf(tag.getFiducialId());
            if(clus == clusterA || clus == clusterB) tags++;
        }
        if(tags >= 2) hiveFrames++;
        else hiveFrames = 0;

        //set hiveState to UPWARDS if five stable frames are observed
        hiveState = hiveFrames >= 5 ? HiveTipState.UPWARDS : HiveTipState.DOWNWARDS;
    }
    /** Fetches the center angle (tx) value of the currently seen cluster
        @return centerTx
     */
    public double centerTx(){
        return centerTx;
    }

    /** Fetches if the Limelight has a target
     *
     * @return centerTx is NaN
     */
    public boolean hasTarget(){
        return !Double.isNaN(centerTx);
    }

    /** Fetches if the current frame is new when looping
     *
     * @return newFrame
     */
    public boolean isNewFrame(){
        return newFrame;
    }
    @Override
    public void test(Gamepad g1, Gamepad g2, TelemetryManager telemetryM) {
        if(g1.dpad_up) {
            setBirdieState(LimelightBirdieState.BASKET);
        } else if(g1.dpad_down) {
            setBirdieState(LimelightBirdieState.INTERIOR);
        } else if(g1.dpad_right) {
            setBirdieState(LimelightBirdieState.SEEK);
        }

        if(!hasResult() ){
            telemetryM.addLine("No valid result");
            return;
        }
        telemetryM.addData("Pipeline: ", result.getPipelineIndex());
        telemetryM.addData("Latency: ", result.getTargetingLatency()+result.getCaptureLatency());
        for(LLResultTypes.FiducialResult tag : result.getFiducialResults()){
            telemetryM.addLine(String.format("Tag %d tx %.1f ty %.1f", tag.getFiducialId(), tag.getTargetXDegrees(), tag.getTargetYDegrees()));
        }
    }
}