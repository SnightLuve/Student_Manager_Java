package com.studentmanager.view;

import com.studentmanager.model.ChartItem;
import com.studentmanager.util.UiUtil;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import javax.swing.UIManager;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.CategoryLabelPositions;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.labels.StandardCategoryItemLabelGenerator;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.data.category.DefaultCategoryDataset;

/** Biểu đồ cột một dãy số, vẽ bằng JFreeChart theo màu và phông chữ của chương trình. */
class BarChart extends ChartPanel {

    private static final Color BAR = new Color(0x2E6FA7);
    private static final Color GRID = new Color(0xE3E8ED);
    /** Nhiều cột hơn số này thì xoay nghiêng chữ dưới chân cột và bỏ số trên đầu cột để khỏi đè nhau. */
    private static final int MAX_WIDE_BARS = 8;

    private final transient DefaultCategoryDataset dataset = new DefaultCategoryDataset();
    private final transient CategoryPlot plot = new CategoryPlot();
    private final transient BarRenderer bars = new BarRenderer();
    private transient List<ChartItem> items = List.of();

    /**
     * @param valueFormat cách viết số trên đầu cột, ví dụ "0.00"
     * @param maxValue giá trị lớn nhất của trục đứng, null để tự tính theo dữ liệu
     */
    BarChart(String valueFormat, Integer maxValue) {
        super(null, false);   // false: vẽ thẳng lên màn hình nên chữ luôn nét
        Font font = UIManager.getFont("Label.font");

        CategoryAxis categories = new CategoryAxis();
        categories.setTickLabelFont(font);
        categories.setTickLabelPaint(UiUtil.MUTED);
        categories.setAxisLinePaint(UiUtil.BORDER);
        categories.setTickMarksVisible(false);

        NumberAxis values = new NumberAxis();
        values.setStandardTickUnits(NumberAxis.createIntegerTickUnits());
        values.setTickLabelFont(font);
        values.setTickLabelPaint(UiUtil.MUTED);
        values.setAxisLineVisible(false);
        values.setTickMarksVisible(false);
        if (maxValue != null) {
            values.setRange(0, maxValue * 1.15);   // chừa chỗ cho số trên đầu cột
        } else {
            values.setUpperMargin(0.15);
        }

        NumberFormat format = new DecimalFormat(valueFormat,
                DecimalFormatSymbols.getInstance(Locale.forLanguageTag("vi")));
        bars.setBarPainter(new StandardBarPainter());   // cột phẳng, không chuyển màu
        bars.setShadowVisible(false);
        bars.setSeriesPaint(0, BAR);
        bars.setMaximumBarWidth(0.1);
        bars.setDefaultItemLabelFont(font);
        bars.setDefaultItemLabelPaint(Color.BLACK);
        bars.setDefaultItemLabelGenerator(new StandardCategoryItemLabelGenerator("{2}", format));
        bars.setDefaultToolTipGenerator((data, row, column) ->
                items.get(column).description() + ": " + format.format(items.get(column).value()));

        plot.setDataset(dataset);
        plot.setDomainAxis(categories);
        plot.setRangeAxis(values);
        plot.setRenderer(bars);
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);
        plot.setRangeGridlinePaint(GRID);
        plot.setRangeGridlineStroke(new BasicStroke(1f));
        plot.setNoDataMessage("Chưa có kết quả nào");
        plot.setNoDataMessageFont(font);
        plot.setNoDataMessagePaint(UiUtil.MUTED);

        JFreeChart chart = new JFreeChart(null, null, plot, false);
        chart.setBackgroundPaint(Color.WHITE);
        setChart(chart);

        setPopupMenu(null);
        setDomainZoomable(false);
        setRangeZoomable(false);
        // Mặc định JFreeChart co giãn hình khi khung quá nhỏ hoặc quá lớn, làm méo chữ
        setMinimumDrawWidth(0);
        setMinimumDrawHeight(0);
        setMaximumDrawWidth(Integer.MAX_VALUE);
        setMaximumDrawHeight(Integer.MAX_VALUE);
        setPreferredSize(new Dimension(300, 190));
    }

    void show(List<ChartItem> newItems) {
        // Mọi cột đều bằng 0 thì coi như chưa có dữ liệu
        items = newItems.stream().allMatch(item -> item.value().signum() == 0) ? List.of() : newItems;
        dataset.clear();
        for (ChartItem item : items) {
            dataset.addValue(item.value(), "", item.label());
        }
        boolean wide = items.size() <= MAX_WIDE_BARS;
        bars.setDefaultItemLabelsVisible(wide);
        plot.getDomainAxis().setCategoryLabelPositions(
                wide ? CategoryLabelPositions.STANDARD : CategoryLabelPositions.UP_45);
    }
}
