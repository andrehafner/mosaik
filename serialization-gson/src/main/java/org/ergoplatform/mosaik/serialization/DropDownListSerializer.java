package org.ergoplatform.mosaik.serialization;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;

import org.ergoplatform.mosaik.model.ui.ViewElement;
import org.ergoplatform.mosaik.model.ui.input.DropDownList;

import java.lang.reflect.Type;
import java.util.LinkedHashMap;
import java.util.Map;

public class DropDownListSerializer implements JsonSerializer<DropDownList>, JsonDeserializer<DropDownList> {

    public static final String KEY_VALUE = "value";
    public static final String KEY_ENABLED = "enabled";
    public static final String KEY_BORDER = "border";
    public static final String KEY_ON_VALUE_CHANGED = "onValueChanged";
    public static final String KEY_MANDATORY = "mandatory";
    public static final String KEY_ENTRIES = "entries";
    public static final String KEY_PLACEHOLDER = "placeholder";
    public static final String KEY_STYLE = "style";
    public static final String KEY_ENTRY_DETAILS = "entryDetails";
    public static final String KEY_ENTRY_IMAGES = "entryImages";
    public static final String KEY_SEARCHABLE = "searchable";

    @Override
    public JsonElement serialize(DropDownList src, Type typeOfSrc, JsonSerializationContext context) {
        JsonObject jsonObject = context.serialize(src, ViewElement.class).getAsJsonObject();

        if (src.getValue() != null) {
            jsonObject.add(KEY_VALUE, context.serialize(src.getValue()));
        }
        if (!src.isEnabled()) {
            jsonObject.add(KEY_ENABLED, context.serialize(src.isEnabled()));
        }
        if (src.getOnValueChangedAction() != null) {
            jsonObject.add(KEY_ON_VALUE_CHANGED, new JsonPrimitive(src.getOnValueChangedAction()));
        }
        if (!src.isMandatory()) {
            jsonObject.add(KEY_MANDATORY, context.serialize(src.isMandatory()));
        }
        if (src.getPlaceholder() != null) {
            jsonObject.add(KEY_PLACEHOLDER, context.serialize(src.getPlaceholder()));
        }
        jsonObject.add(KEY_ENTRIES, context.serialize(src.getEntries()));
        if (src.getStyle() != DropDownList.Style.DROPDOWN) {
            jsonObject.add(KEY_STYLE, context.serialize(src.getStyle()));
        }
        if (!src.getEntryDetails().isEmpty()) {
            jsonObject.add(KEY_ENTRY_DETAILS, context.serialize(src.getEntryDetails()));
        }
        if (!src.getEntryImages().isEmpty()) {
            jsonObject.add(KEY_ENTRY_IMAGES, context.serialize(src.getEntryImages()));
        }
        if (src.isSearchable()) {
            jsonObject.add(KEY_SEARCHABLE, context.serialize(src.isSearchable()));
        }

        if (src.getBorder() == 0) {
            jsonObject.addProperty(KEY_BORDER, 0);
        }
        return jsonObject;
    }

    @Override
    public DropDownList deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        DropDownList dropDownList = new DropDownList();
        JsonObject jsonObject = json.getAsJsonObject();

        ViewElementSerializer.deserializeCommon(jsonObject, dropDownList, context);

        if (jsonObject.has(KEY_VALUE)) {
            dropDownList.setValue(jsonObject.get(KEY_VALUE).getAsString());
        }
        if (jsonObject.has(KEY_ENABLED)) {
            dropDownList.setEnabled(jsonObject.get(KEY_ENABLED).getAsBoolean());
        }
        if (jsonObject.has(KEY_ON_VALUE_CHANGED)) {
            dropDownList.setOnValueChangedAction(jsonObject.get(KEY_ON_VALUE_CHANGED).getAsString());
        }
        if (jsonObject.has(KEY_MANDATORY)) {
            dropDownList.setMandatory(jsonObject.get(KEY_MANDATORY).getAsBoolean());
        }
        if (jsonObject.has(KEY_PLACEHOLDER)) {
            dropDownList.setPlaceholder(jsonObject.get(KEY_PLACEHOLDER).getAsString());
        }
        dropDownList.setEntries(context.<LinkedHashMap>deserialize(jsonObject.get(KEY_ENTRIES), LinkedHashMap.class));

        if (jsonObject.has(KEY_STYLE)) {
            DropDownList.Style style = context.deserialize(jsonObject.get(KEY_STYLE), DropDownList.Style.class);
            // a style this version does not know falls back to the dropdown
            if (style != null) {
                dropDownList.setStyle(style);
            }
        }
        if (jsonObject.has(KEY_ENTRY_DETAILS)) {
            dropDownList.setEntryDetails(stringMap(jsonObject.get(KEY_ENTRY_DETAILS)));
        }
        if (jsonObject.has(KEY_ENTRY_IMAGES)) {
            dropDownList.setEntryImages(stringMap(jsonObject.get(KEY_ENTRY_IMAGES)));
        }
        if (jsonObject.has(KEY_SEARCHABLE)) {
            dropDownList.setSearchable(jsonObject.get(KEY_SEARCHABLE).getAsBoolean());
        }

        JsonElement border = jsonObject.get(KEY_BORDER);
        if (border != null && border.isJsonPrimitive() && border.getAsJsonPrimitive().isNumber()
                && border.getAsBigDecimal().signum() == 0) {
            dropDownList.setBorder(0);
        }
        return dropDownList;
    }

    private static LinkedHashMap<String, String> stringMap(JsonElement json) {
        LinkedHashMap<String, String> map = new LinkedHashMap<>();
        if (json.isJsonObject()) {
            for (Map.Entry<String, JsonElement> entry : json.getAsJsonObject().entrySet()) {
                if (entry.getValue().isJsonPrimitive()) {
                    map.put(entry.getKey(), entry.getValue().getAsString());
                }
            }
        }
        return map;
    }
}
