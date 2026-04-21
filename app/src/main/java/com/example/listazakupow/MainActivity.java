package com.example.listazakupow;

import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    EditText productNameInput, quantityInput;
    Spinner spinnerCategory;
    Button addButton, clearButton;
    RecyclerView recyclerView;

    DatabaseHelper dbHelper;
    ProductAdapter adapter;
    List<Product> productList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        productNameInput = findViewById(R.id.productNameInput);
        quantityInput = findViewById(R.id.quantityInput);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        addButton = findViewById(R.id.addProductButton);
        clearButton = findViewById(R.id.clearListButton);
        recyclerView = findViewById(R.id.recyclerView);

        dbHelper = new DatabaseHelper(this);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadProducts();

        adapter = new ProductAdapter(productList, id -> {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            db.delete("products", "_id=?", new String[]{String.valueOf(id)});

            loadProducts();
            adapter.updateList(productList);
        });

        recyclerView.setAdapter(adapter);

        addButton.setOnClickListener(v -> addProduct());
        clearButton.setOnClickListener(v -> showDialog());
    }

    private void loadProducts() {
        productList = dbHelper.getAllProducts();
    }

    private void addProduct() {
        String name = productNameInput.getText().toString().trim();
        String qtyStr = quantityInput.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();

        if (name.isEmpty()) {
            Toast.makeText(this, R.string.error_name, Toast.LENGTH_SHORT).show();
            return;
        }

        if (qtyStr.isEmpty() || Integer.parseInt(qtyStr) <= 0) {
            Toast.makeText(this, R.string.error_quantity, Toast.LENGTH_SHORT).show();
            return;
        }

        int quantity = Integer.parseInt(qtyStr);

        dbHelper.insertProduct(name, quantity, category);

        productNameInput.setText("");
        quantityInput.setText("");

        loadProducts();
        adapter.updateList(productList);
    }

    private void showDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_title)
                .setMessage(R.string.dialog_message)
                .setPositiveButton("TAK", (d, i) -> {
                    SQLiteDatabase db = dbHelper.getWritableDatabase();
                    db.delete("products", null, null);

                    loadProducts();
                    adapter.updateList(productList);
                })
                .setNegativeButton("ANULUJ", null)
                .show();
    }
}