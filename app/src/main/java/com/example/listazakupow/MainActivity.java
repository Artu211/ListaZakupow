package com.example.listazakupow;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    EditText productNameInput, quantityInput;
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
        addButton = findViewById(R.id.addProductButton);
        clearButton = findViewById(R.id.clearListButton);
        recyclerView = findViewById(R.id.recyclerView);

        dbHelper = new DatabaseHelper(this);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadProducts();

        adapter = new ProductAdapter(productList);
        recyclerView.setAdapter(adapter);

        addButton.setOnClickListener(v -> addProduct());

        clearButton.setOnClickListener(v -> showDialog());
    }

    private void loadProducts() {
        productList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM products", null);

        while (cursor.moveToNext()) {
            productList.add(new Product(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getInt(2)
            ));
        }
        cursor.close();
    }

    private void addProduct() {
        String name = productNameInput.getText().toString().trim();
        String qtyStr = quantityInput.getText().toString().trim();

        if (name.isEmpty()) {
            Toast.makeText(this, R.string.error_name, Toast.LENGTH_SHORT).show();
            return;
        }

        if (qtyStr.isEmpty() || Integer.parseInt(qtyStr) <= 0) {
            Toast.makeText(this, R.string.error_quantity, Toast.LENGTH_SHORT).show();
            return;
        }

        int quantity = Integer.parseInt(qtyStr);

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("quantity", quantity);
        db.insert("products", null, values);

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