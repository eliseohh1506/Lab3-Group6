package com.example.lab3databases;

import androidx.appcompat.app.AppCompatActivity;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    TextView productId;
    EditText productName, productPrice;
    Button addBtn, findBtn, deleteBtn;
    ListView productListView;

    ArrayList<String> productList;
    ArrayAdapter<String> adapter;
    MyDBHandler dbHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        productList = new ArrayList<>();

        // info layout
        productId = findViewById(R.id.productId);
        productName = findViewById(R.id.productName);
        productPrice = findViewById(R.id.productPrice);

        // buttons
        addBtn = findViewById(R.id.addBtn);
        findBtn = findViewById(R.id.findBtn);
        deleteBtn = findViewById(R.id.deleteBtn);

        // listview
        productListView = findViewById(R.id.productListView);

        // db handler
        dbHandler = new MyDBHandler(this);

        // --- Add product ---
        addBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = productName.getText().toString().trim();
                String priceStr = productPrice.getText().toString().trim();

                if (name.isEmpty() || priceStr.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Please enter name and price", Toast.LENGTH_SHORT).show();
                    return;
                }

                Double price = tryParseDouble(priceStr);
                if (price == null) {
                    Toast.makeText(MainActivity.this, "Price must be a valid number", Toast.LENGTH_SHORT).show();
                    return;
                }

                Product product = new Product(name, price);
                dbHandler.addProduct(product);

                productId.setText("");
                productName.setText("");
                productPrice.setText("");

                viewProducts();
                Toast.makeText(MainActivity.this, "Product added", Toast.LENGTH_SHORT).show();
            }
        });

        // --- Find product ---
        findBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = productName.getText().toString().trim();
                if (name.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Enter a product name to find", Toast.LENGTH_SHORT).show();
                    return;
                }

                Product p = dbHandler.findProduct(name);
                if (p != null) {
                    productId.setText(String.valueOf(p.getId()));
                    productName.setText(p.getProductName());
                    productPrice.setText(String.valueOf(p.getProductPrice()));
                    Toast.makeText(MainActivity.this, "Product found", Toast.LENGTH_SHORT).show();
                } else {
                    productId.setText("");
                    Toast.makeText(MainActivity.this, "No product found", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // --- Delete product ---
        deleteBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = productName.getText().toString().trim();
                if (name.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Enter a product name to delete", Toast.LENGTH_SHORT).show();
                    return;
                }

                boolean deleted = dbHandler.deleteProduct(name);
                if (deleted) {
                    productId.setText("");
                    productName.setText("");
                    productPrice.setText("");
                    viewProducts();
                    Toast.makeText(MainActivity.this, "Product deleted", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(MainActivity.this, "Product not found", Toast.LENGTH_SHORT).show();
                }
            }
        });

        viewProducts();
    }

    private void viewProducts() {
        productList.clear();
        Cursor cursor = dbHandler.getData(); // expects columns: 0=id, 1=name, 2=price
        if (cursor.getCount() == 0) {
            // Optional toast; keeping UI quiet if empty
            // Toast.makeText(MainActivity.this, "Nothing to show", Toast.LENGTH_SHORT).show();
        } else {
            while (cursor.moveToNext()) {
                productList.add(cursor.getString(1) + " (" + cursor.getString(2) + ")");
            }
        }
        cursor.close();

        if (adapter == null) {
            adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, productList);
            productListView.setAdapter(adapter);
        } else {
            adapter.notifyDataSetChanged();
        }
    }

    private Double tryParseDouble(String s) {
        try {
            return Double.parseDouble(s);
        } catch (Exception e) {
            return null;
        }
    }
}