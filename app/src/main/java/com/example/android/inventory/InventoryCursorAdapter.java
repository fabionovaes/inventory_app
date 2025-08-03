/*
 * Copyright (C) 2016 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.example.android.inventory;

import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CursorAdapter;
import android.widget.TextView;
import android.widget.Toast;

import com.example.android.inventory.data.InventoryContract;
import com.example.android.inventory.data.InventoryContract.InventoryEntry;

/**
 * {@link InventoryCursorAdapter} is an adapter for a list or grid view
 * that uses a {@link Cursor} of pet data as its data source. This adapter knows
 * how to create list items for each row of pet data in the {@link Cursor}.
 */
public class InventoryCursorAdapter extends CursorAdapter {

    /**
     * Constructs a new {@link InventoryCursorAdapter}.
     *
     * @param context The context
     * @param c       The cursor from which to get the data.
     */
    public InventoryCursorAdapter(Context context, Cursor c) {
        super(context, c, 0 /* flags */);
    }

    /**
     * Makes a new blank list item view. No data is set (or bound) to the views yet.
     *
     * @param context app context
     * @param cursor  The cursor from which to get the data. The cursor is already
     *                moved to the correct position.
     * @param parent  The parent to which the new view is attached to
     * @return the newly created list item view.
     */
    @Override
    public View newView(Context context, Cursor cursor, ViewGroup parent) {
        // Inflate a list item view using the layout specified in list_item.xml
        return LayoutInflater.from(context).inflate(R.layout.list_item, parent, false);
    }

    /**
     * This method binds the pet data (in the current row pointed to by cursor) to the given
     * list item layout. For example, the name for the current pet can be set on the name TextView
     * in the list item layout.
     *
     * @param view    Existing view, returned earlier by newView() method
     * @param context app context
     * @param cursor  The cursor from which to get the data. The cursor is already moved to the
     *                correct row.
     */
    @Override
    public void bindView(View view, final Context context, final Cursor cursor) {

        Button saleButton = view.findViewById(R.id.sale_button);

        // Find individual views that we want to modify in the list item layout
        TextView productNameTextView = (TextView) view.findViewById(R.id.name);
        TextView priceTextView = (TextView) view.findViewById(R.id.price);
        TextView quantityTextView = (TextView) view.findViewById(R.id.quantity);
   //     TextView supplierTextView = (TextView) view.findViewById(R.id.supplier_name);
   //     TextView supplierPhoneTextView = (TextView) view.findViewById(R.id.supplier_phone);



        // Find the columns of pet attributes that we're interested in
        int productNameColumnIndex = cursor.getColumnIndex(InventoryEntry.COLUMN_PRODUCT_NAME);
        int priceColumnIndex = cursor.getColumnIndex(InventoryEntry.COLUMN_PRICE);
        int quantityColumnIndex = cursor.getColumnIndex(InventoryEntry.COLUMN_QUANTITY);
   //     int supplierColumnIndex = cursor.getColumnIndex(InventoryEntry.COLUMN_SUPPLIER_NAME);
     //   int supplierPhoneColumnIndex = cursor.getColumnIndex(InventoryEntry.COLUMN_SUPPLIER_PHONE_NUMBER);



        // Read the pet attributes from the Cursor for the current pet
        String productName = cursor.getString(productNameColumnIndex);
        String poductPrice = cursor.getString(priceColumnIndex);
        final int inventoryQuantity = cursor.getInt(quantityColumnIndex);
    //    String supplierName = cursor.getString(supplierColumnIndex);
    //    String supplierPhone = cursor.getString(supplierPhoneColumnIndex);


        // If the pet breed is empty string or null, then use some default text
        // that says "Unknown breed", so the TextView isn't blank.
        if (TextUtils.isEmpty(poductPrice)) {
            poductPrice = context.getString(R.string.undefine_price);
        }

        // Update the TextViews with the attributes for the current pet
        productNameTextView.setText(productName);
        priceTextView.setText(poductPrice);
        quantityTextView.setText(String.valueOf(inventoryQuantity));
     //   supplierTextView.setText(supplierName);
     //   supplierPhoneTextView.setText(supplierPhone);


    // OnClickListener for Sale button
    // When clicked it reduces the number in stock by 1.
    final String id = cursor.getString(cursor.getColumnIndex(InventoryContract.InventoryEntry._ID));

        saleButton.setOnClickListener(new View.OnClickListener() {
        @Override
        public void onClick(View view) {
            if (inventoryQuantity > 0) {
                Uri currentInventoyUri = ContentUris.withAppendedId(InventoryContract.InventoryEntry.CONTENT_URI, Long.parseLong(id));
                ContentValues values = new ContentValues();
                values.put(InventoryEntry.COLUMN_QUANTITY, inventoryQuantity - 1);
                context.getContentResolver().update(currentInventoyUri, values, null, null);
                swapCursor(cursor);
                // Check if out of stock to display toast
                if (inventoryQuantity == 1) {
                    Toast.makeText(context, R.string.toast_out_of_stock, Toast.LENGTH_SHORT).show();
                }
            }
        }
    });
}}
