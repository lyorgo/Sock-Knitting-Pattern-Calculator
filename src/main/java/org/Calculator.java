package org;

import java.util.ArrayList;

import static java.lang.Math.max;
import static java.lang.Math.min;
import static org.Util.roundToEven;
import static org.Util.roundToOdd;


public class Calculator {

    double ankleCirc = 0;
    double footCirc = 0;
    double footHeight = 0;
    double footLength = 0;

    double patchHeightCm = 0;
    double patchWidthCm = 0;
    double patchHeightSt = 0;
    double patchWidthSt = 0;

    //double stretchiness = 0;
    double shrinker = 0;

    static final double toeHeightFraction=0.25;
    static final double circMeasuringFraction=0.4;
    static final double heightFractionRoundable=0.05;  //maximum fraction of height that can be rounded away



    public void setFootMeasures(double a, double b, double c, double d){
        ankleCirc = a;
        footCirc = b;
        footHeight = c;
        footLength = d;
        assert a > 0 && b > 0 && c > 0 && d > 0;
    }

    public void setPatchMeasures(double a, double b){
        patchHeightCm = a;
        patchWidthCm = b;
        assert a > 0 && b > 0;
    }
    public void setPatchCounts(int a, int b){
        patchHeightSt = a;
        patchWidthSt = b;
        assert a > 0 && b > 0;
    }
    public void setStretchiness(double a){
        shrinker = 100/(100 + a);
    }

    /**
     * @return get the width multiplier to convert stitches to centimeters
     */
    public double getWidthCmMult(){ return patchWidthCm/(patchWidthSt*shrinker); }
    /**
     * @return get the width multiplier to convert centimeters to stitches
     */
    public double getWidthStMult(){ return patchWidthSt*shrinker/patchWidthCm; }
    /**
     * @return get the height multiplier to convert stitches to centimeters
     */
    public double getHeightCmMult(){ return patchHeightCm/patchHeightSt; }
    /**
     * @return get the height multiplier to convert centimeters to stitches
     */
    public double getHeightStMult(){ return patchHeightSt/patchHeightCm; }

    int getStitchesCast(){
        return roundToEven(ankleCirc*getWidthStMult());
    }

    int getRibbedRows(){
        return (int)Math.round(footHeight*0.2*getHeightStMult());
    }

    /**
     * @return odd height for the additional stitches to knit for heel
     */
    int getHeelHeightOdd(){
        int plainRowsHalf = getPlainRows(getRibbedRows())/2;
        if(plainRowsHalf %2 == 0){
            return roundToOdd(footHeight*getHeightStMult())- plainRowsHalf;
        }
        else{
            return roundToEven(footHeight*getHeightStMult()) - plainRowsHalf; //heelMid needs to have the same parity as heelWidth
        }
    }
    /**
     * @return height for the additional stitches to knit for heel when it cannot be rounded to odd
     */
    int getHeelHeightAny(){
        return (int)Math.round(footHeight*getHeightStMult()) - getPlainRows(getRibbedRows())/2;
    }
    /**
     * @return height for the additional stitches to knit for heel
     */
    int getHeelHeight(){
        // if one row is less than 5%, we can choose an odd number of rows (simpler)
        if (getHeightCmMult()/footHeight <= heightFractionRoundable){
            return getHeelHeightOdd();
        }
        return getHeelHeightAny();
    }

    int getPlainRows(int ribbedRows){
        return roundToEven(ribbedRows);
    }
    int getHeelWidth(){
        return getStitchesCast()/2;
    }

    /**
     * @return the middle value for when the heel is split, same parity as heelWidth
     */
    public int getHeelMid(){
        int heelWidth = getHeelWidth();
        if(heelWidth %2 == 0){
            return roundToEven(heelWidth/2.0);
        }
        else{
            return roundToOdd(heelWidth/2.0); //heelMid needs to have the same parity as heelWidth
        }
    }
    /**
     * @return the side value for when the heel is split
     */
    int getHeelSide(int heelWidth, int heelMid ){
        return (heelWidth - heelMid)/2; //heelMid has to have the same parity as heelWidth
    }
    /**
     * @return eighth of the cast (ankle circumference) stitches
     */
    int getEighthCirc(){
        return (int)Math.floor(getStitchesCast()/8.0);
    }
    /**
     * @return the number of stitches to take up from the sides of heelHeight
     * @param height - heel height
     */
    int getTakenUp(int height){
        double heightCm = height * getHeightCmMult();
        int eighthCirc = getEighthCirc();
        double eighthCircCm = eighthCirc * getWidthCmMult();
        // calculating the third side of a triangle when there is an angle of degree 100 between these 2
        double diagonalCm = Math.pow((Math.pow(heightCm, 2) +  Math.pow(eighthCircCm, 2) + 0.3473*heightCm*eighthCircCm), 0.5);
        int diagonal = (int)Math.round(diagonalCm*getWidthStMult());
        return diagonal - eighthCirc;
    }

    /**
     * Checks that there is enough space to do the contractions required for getContractionList() if each stitches height is at most its width
     * Parameters are the inputs of FootPanel in their original order
     * @return true if there isn't enough space
     */
    public static boolean validateFootMeasures(double ankleCirc, double footCirc, double footHeight, double footLength){
        boolean error = false;
        double heightCm = footHeight*0.9;
        double eighthCircCm = ankleCirc/8;
        double diagonalCm = Math.pow((Math.pow(heightCm, 2) +  Math.pow(eighthCircCm, 2) + 0.3473*heightCm*eighthCircCm), 0.5);

        double takenUpCm = diagonalCm - eighthCircCm;
        double oldWidthCm = ankleCirc/4 + ankleCirc/2 + 2*takenUpCm;
        double contractionCm = (oldWidthCm - footCirc)/2;
        double x = footLength*(1-circMeasuringFraction);
        if (contractionCm <= 0) error = true; //pattern includes contractions, can't do expansion instead
        if (x - ankleCirc/4 - contractionCm <= 0) error = true; //being careful here assuming that knitting height can be as large as width

        return error;
    }

    /**
     * @return the even number of stitches of foot circumference
     */
    int getCirc2St(){
        return roundToEven(footCirc*getWidthStMult());
    }

    /**
     * @return All needed measures for initiating StartSock panel
     */
    public int[] getSockStartMeasures(){
        int ribbedRows = getRibbedRows();
        return new int[]{getStitchesCast(), ribbedRows, getPlainRows(ribbedRows)};
    }
    /**
     * @return All needed measures for initiating SockHeel panel
     */
    public int[] getHeelMeasures(){
        int heelWidth = getHeelWidth();
        int heelMid = getHeelMid();
        return new int[]{getHeelWidth(), getHeelHeight(), getHeelMid(), getHeelSide(heelWidth,  heelMid)};
    }
    /**
     * @return All needed measures for initiating HeelTriangles panel
     */
    public int[] getTriangleMeasures(){
        int heelHeight = getHeelHeight();
        System.out.println(getContractionList());
        return new int[]{getTakenUp(heelHeight), heelHeight, getEighthCirc(), getHeelMid()};
    }

    /**
     *
     * @return the list of contractions to do for the SockBody panel,
     * in the format of a list of plain row numbers, after each of which there is a contraction row
     */
    public ArrayList<Integer> getContractionList(){
        int heelHeight = getHeelHeight();
        int takenUp = getTakenUp(heelHeight);

        // heel bottom + half of the ankle circumference + added on each side, this must be even
        int oldWidth = getHeelMid() + getHeelWidth() + 2*takenUp;
        int newWidth = getCirc2St();

        //every contraction is done symmetrically on both sides
        int contractions = (oldWidth -  newWidth)/2; //since both are even, this is divisible

        //the number of rows knitted is two times heelside, since on each row one from one side is contracted
        int footBaseDone = 2* getHeelSide(getHeelWidth(),  getHeelMid());
        //For even heelHeight, one additional row is knitted through the base of the heel to adjust the direction
        if (heelHeight%2 == 0){
            footBaseDone += 1;
        }
        // footCirc is measured at 40% from the toes
        double contractionHeightCm = footLength*(1-circMeasuringFraction) - footBaseDone*getHeightCmMult();
        double contrRows = contractionHeightCm* getHeightStMult();
        // We will have an array like 1 2 2 3 3 3 4 5 5 ..., that has "contractions" elements and sums up to "contrRows"
        ArrayList<Integer> knitRows = new ArrayList<>();
        int elem = 1;
        int totalSum = contractions*(elem+1); //we are counting the contraction rows and the elem rows, every knitRows element will be 1 higher than here
        knitRows.add(elem);
        for (int i = 1; i < contractions; i++){
            int c_left = contractions - i;
            double sum_left = contrRows - totalSum;
            //this arithmetic sequence is recalculated every iteration to compensate for the cases where the number
            //would always be rounded up or always down
            int addition = (int) Math.round(2*sum_left/(c_left*(c_left+1))); //arithmetic series
            elem += addition;
            totalSum += c_left*addition;
            knitRows.add(elem);
        }
        int allButToesSt = (int) Math.round(footLength*(1.0 - toeHeightFraction)*getHeightStMult());
        knitRows.add(allButToesSt - footBaseDone - totalSum - 1); //adding the final rows to do straight before getFinalRoundStitchesBeforeToe()
        return knitRows;
    }

    /**
     * @return the number of rows between contractions and toe, used in SockBody
     */
    public int getFinalRoundStitchesBeforeToe(){
        int circ = getCirc2St();
        int base = getHeelMid();
        int side_length = (circ - 2*base)/2; //since circ is even, this is divisible
        return 2*base + (int)Math.round(1.5*side_length) -1; //at this point, we are before the base, but we have changed the start of the base by 1 stitch
    }

    /**
     * @return a list pf pairs, each of which denotes a row to knit in Toes panel. Each pair includes a start value and length.
     */
    public ArrayList<int[]> getToeShapeData(){
        int width = getCirc2St()/2;
        int toesStHeight = (int) Math.round(footLength*toeHeightFraction*getHeightStMult());
        return ToePatternGen.getToeRowsData(width, toesStHeight);
    }


    public static class ToePatternGen {

        /**
         * Generates toe knitting data
         * @param w - the number of stitches to start with
         * @param h - the number of rows to stitch for toes
         * @return the list of row data
         */
        public static ArrayList<int[]> getToeRowsData(int w, int h){

            ArrayList<int[]> results = new ArrayList<>();
            double startMarginFactor = 0.25; // a value between 0 and 1
            double xInterval = 1.0/(w-0.5*(1-startMarginFactor));
            double yInterval = 1.0/(h-0.5);
            double xStart = xInterval*startMarginFactor/2.0; //close to the start because we want the reductions to start soon
            int j_min = 0;
            int j_max = w-1;
            for (int i = 0; i < h; i++){
                double y = i*yInterval;
                for (int j = j_min; j <= j_max; j++){
                    double x = xStart + j*xInterval;
                    if (toeShapeFunc(x) > y){
                        j_min = j;
                        break;
                    }
                }
                for (int j = j_max; j >= j_min; j--){
                    double x = xStart + j*xInterval;
                    if (toeShapeFunc(x) > y){
                        j_max =  j;
                        break;
                    }
                }
                results.add(new int[]{j_min, (j_max - j_min + 1)});
            }
            return results;
        }

        /**
         * generic function calculator for input (inp) in the range from 0 to 1
         * the remaining parameters are function parameters
         */
        private static double func(double mult1, double mult2, double exp1, double exp2, double xShift, double yShift, boolean mirror, double inp){
            double x = inp + xShift;
            if (mirror) x = 1- inp + xShift;
            double y = mult1*Math.pow(x, exp1) + mult2*Math.pow(x, exp2) + yShift;
            return max(0, min(1, y));
        }

        /**
         * @param inp in the range from 0 to 1
         * @return the y coordinate in the toe function if input is the x coordinate
         */
        private static double toeShapeFunc(double inp){
            assert inp <= 1;
            assert inp >= 0;
            if (inp <= 0.03) {
                return func(-0.4027, 0, -0.6, 0, 0.116, 1.464, false, inp);
            }
            else if (inp <= 0.763){
                return func(-0.7496, -0.1367, -1.5, 3, 0.577, 1.802, false, inp);
            }
            else{
                return func(-0.0622, 0, -0.85, 0, 0.03, 1.182, true, inp);
            }
        }

    }
}
