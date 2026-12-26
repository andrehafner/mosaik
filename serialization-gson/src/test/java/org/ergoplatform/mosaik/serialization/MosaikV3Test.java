package org.ergoplatform.mosaik.serialization;

import junit.framework.TestCase;

import org.ergoplatform.mosaik.jackson.MosaikSerializer;
import org.ergoplatform.mosaik.model.ViewContent;
import org.ergoplatform.mosaik.model.ui.ForegroundColor;
import org.ergoplatform.mosaik.model.ui.Icon;
import org.ergoplatform.mosaik.model.ui.IconType;
import org.ergoplatform.mosaik.model.ui.LazyLoadBox;
import org.ergoplatform.mosaik.model.ui.input.DropDownList;
import org.ergoplatform.mosaik.model.ui.input.TextInputField;
import org.ergoplatform.mosaik.model.ui.layout.Box;
import org.ergoplatform.mosaik.model.ui.layout.Card;
import org.ergoplatform.mosaik.model.ui.layout.Column;
import org.ergoplatform.mosaik.model.ui.text.Button;
import org.ergoplatform.mosaik.model.ui.text.Label;
import org.ergoplatform.mosaik.model.ui.text.LabelStyle;
import org.junit.Assert;

/**
 * The elements and properties added with Mosaik 3
 */
public class MosaikV3Test extends TestCase {

    private Column buildV3View() {
        Column column = new Column();

        Label label = new Label();
        label.setText("Confirmed");
        label.setStyle(LabelStyle.CAPTION);
        label.setTextColor(ForegroundColor.SUCCESS);
        column.addChild(label);

        Label mono = new Label();
        mono.setText("9f5c");
        mono.setStyle(LabelStyle.MONOSPACE);
        mono.setTextColor(ForegroundColor.ERROR);
        column.addChild(mono);

        Button button = new Button();
        button.setText("Cancel order");
        button.setStyle(Button.ButtonStyle.DESTRUCTIVE);
        column.addChild(button);

        Icon icon = new Icon();
        icon.setIconType(IconType.CHECK_CIRCLE);
        icon.setTintColor(ForegroundColor.WARNING);
        column.addChild(icon);

        Card card = new Card();
        card.setTint(ForegroundColor.WARNING);
        card.addChild(new Box());
        column.addChild(card);

        DropDownList segmented = new DropDownList();
        segmented.setId("slippage");
        segmented.getEntries().put("0.5", "0.5 %");
        segmented.getEntries().put("1", "1 %");
        segmented.setValue("1");
        segmented.setStyle(DropDownList.Style.SEGMENTED);
        column.addChild(segmented);

        DropDownList chooser = new DropDownList();
        chooser.setId("token");
        chooser.getEntries().put("erg", "ERG");
        chooser.getEntries().put("sigusd", "SigUSD");
        chooser.getEntryDetails().put("erg", "12.5 available");
        chooser.getEntryImages().put("erg", "icons/erg.png");
        chooser.setSearchable(true);
        chooser.setPlaceholder("Choose a token");
        column.addChild(chooser);

        LazyLoadBox lazyLoadBox = new LazyLoadBox();
        lazyLoadBox.setRequestUrl("status");
        lazyLoadBox.setLoadDelay(10);
        column.addChild(lazyLoadBox);

        return column;
    }

    public void testGsonRoundTrip() {
        Column column = buildV3View();
        String json = new org.ergoplatform.mosaik.serialization.MosaikSerializer().toJson(new ViewContent(column));
        ViewContent parsed = new org.ergoplatform.mosaik.serialization.MosaikSerializer().viewContentFromJson(json);
        Assert.assertEquals(column, parsed.getView());

        DropDownList chooser = (DropDownList) ((Column) parsed.getView()).getChildren().get(6);
        Assert.assertTrue(chooser.opensChooser());
        Assert.assertEquals("12.5 available", chooser.getEntryDetails().get("erg"));
        Assert.assertEquals("icons/erg.png", chooser.getEntryImages().get("erg"));
        Assert.assertEquals("Choose a token", chooser.getPlaceholder());
        Assert.assertEquals(10, ((LazyLoadBox) ((Column) parsed.getView()).getChildren().get(7)).getLoadDelay());
    }

    public void testJacksonRoundTrip() throws Exception {
        Column column = buildV3View();
        String json = MosaikSerializer.getMosaikMapper().writeValueAsString(new ViewContent(column));
        ViewContent parsed = new org.ergoplatform.mosaik.serialization.MosaikSerializer().viewContentFromJson(json);
        Assert.assertEquals(column, parsed.getView());
    }

    public void testOptionalFieldBorders() throws Exception {
        org.ergoplatform.mosaik.serialization.MosaikSerializer gson =
                new org.ergoplatform.mosaik.serialization.MosaikSerializer();
        Column column = new Column();
        TextInputField amount = new TextInputField();
        DropDownList pool = new DropDownList();
        pool.getEntries().put("erg-meow", "ERG / MEOW");
        pool.setSearchable(true);
        column.addChild(amount);
        column.addChild(pool);

        ViewContent view = new ViewContent(column);
        Assert.assertFalse(gson.toJson(view).contains("\"border\""));
        Assert.assertFalse(MosaikSerializer.getMosaikMapper().writeValueAsString(view).contains("\"border\""));

        amount.setBorder(0);
        pool.setBorder(0);
        for (String json : new String[]{gson.toJson(view), MosaikSerializer.getMosaikMapper().writeValueAsString(view)}) {
            Column parsed = (Column) gson.viewContentFromJson(json).getView();
            Assert.assertEquals(0, ((TextInputField) parsed.getChildren().get(0)).getBorder());
            Assert.assertEquals(0, ((DropDownList) parsed.getChildren().get(1)).getBorder());
            Assert.assertEquals(column, parsed);
        }
    }

    /**
     * Mosaik 2 content has none of the new properties and must give the former behaviour
     */
    public void testDefaultsForMosaik2Content() {
        String json = "{\"view\":{\"type\":\"Column\",\"children\":["
                + "{\"type\":\"Card\"},"
                + "{\"type\":\"DropDownList\",\"id\":\"a\",\"entries\":{\"x\":\"X\"}},"
                + "{\"type\":\"LazyLoadBox\",\"url\":\"u\"}"
                + "]}}";
        Column column = (Column) new org.ergoplatform.mosaik.serialization.MosaikSerializer().viewContentFromJson(json).getView();
        Assert.assertEquals(ForegroundColor.DEFAULT, ((Card) column.getChildren().get(0)).getTint());
        DropDownList list = (DropDownList) column.getChildren().get(1);
        Assert.assertEquals(DropDownList.Style.DROPDOWN, list.getStyle());
        Assert.assertFalse(list.opensChooser());
        Assert.assertEquals(0, ((LazyLoadBox) column.getChildren().get(2)).getLoadDelay());

        // and nothing new is written for elements that don't use the new properties
        String out = new org.ergoplatform.mosaik.serialization.MosaikSerializer().toJson(new ViewContent(column));
        for (String key : new String[]{"tint", "style", "entryDetails", "entryImages", "searchable", "loadDelay"}) {
            Assert.assertFalse(key, out.contains("\"" + key + "\""));
        }
    }

    /**
     * Values of a later Mosaik version in the properties that are safe to send to any
     * executor must not break the view
     */
    public void testUnknownValuesOfSafeProperties() {
        String json = "{\"view\":{\"type\":\"Column\",\"children\":["
                + "{\"type\":\"Card\",\"tint\":\"FROM_THE_FUTURE\"},"
                + "{\"type\":\"DropDownList\",\"id\":\"a\",\"style\":\"FROM_THE_FUTURE\",\"entries\":{\"x\":\"X\"}}"
                + "]}}";
        Column column = (Column) new org.ergoplatform.mosaik.serialization.MosaikSerializer().viewContentFromJson(json).getView();
        Assert.assertEquals(ForegroundColor.DEFAULT, ((Card) column.getChildren().get(0)).getTint());
        Assert.assertEquals(DropDownList.Style.DROPDOWN, ((DropDownList) column.getChildren().get(1)).getStyle());
    }
}
