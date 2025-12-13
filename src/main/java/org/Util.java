package org;

import com.jidesoft.swing.CheckBoxTree;
import com.jidesoft.swing.CheckBoxTreeCellRenderer;
import org.w3c.dom.Element;
import org.w3c.dom.svg.SVGDocument;

import javax.swing.*;
import javax.swing.tree.*;
import java.awt.*;
import java.util.Objects;

public interface Util {

    Color transparent =new Color(1f,0f,0f,0f );

    String strDouble = "double";
    String strInt = "int";
    String strCm = "cm";
    String strStitches = "stitches";
    String percent = "%";

    /**
     * Function to parse InputPanel input data
     * @param input input as String
     * @return input as Double
     */
    static double parseDouble(String input) {
        String text = input.replaceAll(",",".").replaceAll(" ","");
        int decimals = text.length() - text.replace(".", "").length();
        if (decimals > 1){
            throw new NumberFormatException("Use at most one comma or dot symbol");
        }
        return Double.parseDouble(text);
    }

    /**
     * Function to parse InputPanel input data
     * @param input input as String
     * @return input as int
     */
    static int parseInt(String input) {
        String text = input.replaceAll(",",".").replaceAll(" ","");
        double val = Double.parseDouble(text);
        if (Math.round(val) == val){
            return (int) val;
        }
        else throw new NumberFormatException("Value has decimal points");
        //return Integer.parseInt(text);
    }

    /**
     * Rounds to nearest even value, a value in the middle is rounded up
     * @param val - value to round
     * @return even integer
     */
    static int roundToEven(double val) {
        return (int) (Math.round(val/2)*2);
    }

    /**
     * Rounds to nearest odd value, a value in the middle is rounded up
     * @param val - value to round
     * @return odd integer
     */
    static int roundToOdd(double val) {
        return (int) (Math.round((val+1)/2)*2 -1);
    }

    /**
     * @param c - JComponent whose font is to be updated
     * @param size - the size to be updated to
     */
    static void updateFont(JComponent c, double size) {
        if (c == null) return;
        java.awt.Font currentFont = c.getFont();
        if(currentFont != null) {
            c.setFont(currentFont.deriveFont((float) size));
        }
    }

    /**
     * @param t - CheckBoxTree whose font is to be updated
     * @param size - the size to be updated to
     */
    static void updateFont(CheckBoxTree t, double size) {
        if (t == null) return;
        java.awt.Font currentFont = t.getFont();
        if(currentFont != null) {
            t.setFont(currentFont.deriveFont((float) size));

            CheckBoxTreeCellRenderer renderer = (CheckBoxTreeCellRenderer) t.getCellRenderer();
            renderer.setFont(currentFont.deriveFont((float) size));
            DefaultTreeCellRenderer actualRenderer = (DefaultTreeCellRenderer) renderer.getActualTreeRenderer();
            actualRenderer.setFont(currentFont.deriveFont((float) size));

        }
    }

    /**
     * Get a CheckBoxTree from a swing Tree
     * @param root - MutableTreeNode that is the root of the tree
     * @param font - font to be used
     * @return CheckBoxTree for InstructionPanel
     */
    static CheckBoxTree getTree(MutableTreeNode root, double font){
        CheckBoxTree checkBoxTree = new CheckBoxTree(root)
        {
            public boolean isCheckBoxEnabled(TreePath path) {
                if (path.getParentPath() == null || path.getParentPath().getParentPath() == null) return false;
                return true;
            }
        };
        CheckBoxTreeCellRenderer renderer = (CheckBoxTreeCellRenderer) checkBoxTree.getCellRenderer();

        DefaultTreeCellRenderer actualRenderer =  new DefaultTreeCellRenderer ()
        {
            public Component getTreeCellRendererComponent ( JTree tree, Object value, boolean sel,
                                                            boolean expanded, boolean leaf, int row,
                                                            boolean hasFocus )
            {
                JLabel label = ( JLabel ) super
                        .getTreeCellRendererComponent ( tree, value, sel, expanded, leaf, row,
                                hasFocus );
                label.setText(" " + label.getText());
                return label;
            }
        } ;

        actualRenderer.setLeafIcon(null);
        actualRenderer.setClosedIcon(null);
        actualRenderer.setOpenIcon(null);

        renderer.setActualTreeRenderer(actualRenderer);
        if (font > 0) updateFont(checkBoxTree, font);
        checkBoxTree.setOpaque(false);
        checkBoxTree.setRootVisible(false);
        checkBoxTree.getCheckBoxTreeSelectionModel().setDigIn(false);
        checkBoxTree.setCheckBoxEnabled(false);
        return checkBoxTree;
    }

    class SquareSVG{
        final static String stroke = "stroke";
        final static String strokeW = "stroke-width";
        final static String fill = "fill";
        final static String stroke_default = "#000000";
        final static String strokeW_default = "0.5";
        final static String fill_default = "none";
        final static String stroke_highlighted = "#ffffff";
        final static String strokeW_highlighted = "0.7";
        final static String fill_highlighted = "#37678a";

        /**
         * Highlight an svgDoc row
         * @param svgDoc - the svg document
         * @param index - row index from the bottom, starting from 0
         */
        public static void highlightSvg(SVGDocument svgDoc, int index){
            resetElement(svgDoc.getElementById("row"+(index-1)));
            resetElement(svgDoc.getElementById("row"+(index+1)));
            highlightElement(svgDoc.getElementById("row"+index));
        }

        /**
         * Reset svg row to normal colors
         * @param svgDoc - the svg document
         * @param index - row index from the bottom, starting from 0
         */
        public static void resetSVG(SVGDocument svgDoc, int index){
            resetElement(svgDoc.getElementById("row"+index));
        }

        private static void resetElement(Element e){
            if (e != null) {
                e.setAttribute(fill, fill_default);
                e.setAttribute(stroke, stroke_default);
                e.setAttribute(strokeW, strokeW_default);
            }
        }
        private static void highlightElement(Element e){
            if (e != null) {
                e.setAttribute(fill, fill_highlighted);
                e.setAttribute(stroke, stroke_highlighted);
                e.setAttribute(strokeW, strokeW_highlighted);
            }
        }
    }

    class InstructionCheckBoxes{

        /**
         * @param indexes (in a two-tiered list)
         * @param shift 1 or -1 for next or previous node compared to indexes
         * @return the objects Object[] in the tree in the path from root to node, null if shift is not possible
         */
        static Object[]  getShiftedTreePath(CheckBoxTree checkBoxTree, int[] indexes, int shift){
            assert Math.abs(shift) == 1;
            Objects.requireNonNull(checkBoxTree);
            Objects.requireNonNull(indexes);
            assert indexes.length > 0;
            TreeModel model= checkBoxTree.getCheckBoxTreeSelectionModel().getModel();
            int mainIndex = indexes[0];
            Object mainCheck = model.getChild(model.getRoot(), mainIndex);
            Object [] path;
            if((indexes.length >= 2) && (0 <= indexes[1]+shift) && (indexes[1]+shift < model.getChildCount(mainCheck))){ //if the next sub-checkbox is under the same main checkbox
                Object minorCheck = model.getChild(mainCheck, indexes[1]+shift);
                path = new Object[]{model.getRoot(), mainCheck, minorCheck};
            }
            else{
                if (mainIndex+shift >= model.getChildCount(model.getRoot())) return null; //the current main checkbox is the last, nothing to select
                if (mainIndex+shift < 0) return null; //the current main checkbox is the first, nothing to select
                mainCheck = model.getChild(model.getRoot(), mainIndex+shift);
                if (model.getChildCount(mainCheck) > 0){ //new main checkbox has children
                    int index = 0;
                    if (shift == -1) index= model.getChildCount(mainCheck) -1;
                    Object minorCheck = model.getChild(mainCheck, index);
                    path = new Object[]{model.getRoot(), mainCheck, minorCheck};
                }
                else { //next main checkbox has no children
                    path = new Object[]{model.getRoot(), mainCheck};
                }
            }
            //TreePath tPath = new TreePath(path);
            return path;
        }

        /**
         * @param indexes (in a two-tiered list)
         * @return the objects Object[] in the tree in the path from root to node
         */
        static Object[] getTreePath(CheckBoxTree checkBoxTree, int[] indexes){
            Objects.requireNonNull(checkBoxTree);
            Objects.requireNonNull(indexes);
            assert indexes.length > 0;
            TreeModel model= checkBoxTree.getCheckBoxTreeSelectionModel().getModel();
            Object mainCheck = model.getChild(model.getRoot(), indexes[0]);
            if((indexes.length >= 2) && (0 <= indexes[1]) && (indexes[1] < model.getChildCount(mainCheck))){ //if the next sub-checkbox is under the same main checkbox
                Object minorCheck = model.getChild(mainCheck, indexes[1]);
                return new Object[]{model.getRoot(), mainCheck, minorCheck};
            }
            return new Object[]{model.getRoot(), mainCheck};
        }

        /**
         * @param index (in a linear list)
         * @return int[] indexes in two-tiered list, null if index is too large
         */
        public static int[] findCheckbox(CheckBoxTree checkBoxTree, int index) {
            assert index >=0;
            TreeModel model= checkBoxTree.getCheckBoxTreeSelectionModel().getModel();
            model.getRoot();
            int main_count = model.getChildCount(model.getRoot());
            int count = 0;

            for (int i=0; i<main_count; i++){
                Object mainCheck = model.getChild(model.getRoot(), i);
                int count_minor = model.getChildCount(mainCheck);
                if (count_minor > 0){
                    if (count + count_minor > index){ // if the current "mainCheck" is the one whose child we are looking for
                        return new int[]{i, index - count};
                    }
                    count += count_minor;
                }
                else{ //the current "mainCheck" has no children
                    if (count >= index) return new int[]{i};
                    count++;
                }
            }

            return null;
        }

    }
}
