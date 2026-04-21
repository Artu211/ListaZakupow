package com.example.listazakupow;

import android.view.*;
import android.widget.*;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {

    private List<Product> products;
    private OnDeleteClickListener listener;

    public interface OnDeleteClickListener {
        void onDeleteClick(int id);
    }

    public ProductAdapter(List<Product> products, OnDeleteClickListener listener) {
        this.products = products;
        this.listener = listener;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, quantity, category;
        ImageButton btnDelete;

        public ViewHolder(View view) {
            super(view);
            name = view.findViewById(R.id.productName);
            quantity = view.findViewById(R.id.productQuantity);
            category = view.findViewById(R.id.productCategory);
            btnDelete = view.findViewById(R.id.btnDelete);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Product p = products.get(position);

        holder.name.setText(p.name);
        holder.quantity.setText("Ilość: " + p.quantity);
        holder.category.setText("Kategoria: " + p.category);

        holder.btnDelete.setOnClickListener(v -> {
            listener.onDeleteClick(p.id);
        });
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    public void updateList(List<Product> newList) {
        products = newList;
        notifyDataSetChanged();
    }
}