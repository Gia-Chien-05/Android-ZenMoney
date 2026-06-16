package nhom9.quanlychitieu.zenmoney;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {

    private List<CategoryModel> list;
    private CategoryActionListener listener;

    public interface CategoryActionListener {
        void onEdit(CategoryModel category);
        void onDelete(CategoryModel category);
    }

    public CategoryAdapter(List<CategoryModel> list, CategoryActionListener listener) {
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_category, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CategoryModel model = list.get(position);
        holder.txtName.setText(model.getName());

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEdit(model);
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(model);
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public void updateList(List<CategoryModel> newList) {
        this.list = newList;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtName;
        ImageView btnEdit, btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtName = itemView.findViewById(R.id.txtCategoryName);
            btnEdit = itemView.findViewById(R.id.btnEditCategory);
            btnDelete = itemView.findViewById(R.id.btnDeleteCategory);
        }
    }
}
