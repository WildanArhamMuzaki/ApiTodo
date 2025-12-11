package com.unimus.apitodo;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout; // Import ini harus ada
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder; // Import ini harus ada

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TodoAdapter extends RecyclerView.Adapter<TodoAdapter.ViewHolder> {

    List<Todo> list;

    public TodoAdapter(List<Todo> list) {
        this.list = list;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_todo, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, @SuppressLint("RecyclerView") int position) {
        holder.title.setText(list.get(position).getTitle());

        holder.itemView.setOnClickListener(v -> {
            // Mengganti AlertDialog standar dengan MaterialAlertDialogBuilder
            MaterialAlertDialogBuilder dialog = new MaterialAlertDialogBuilder(v.getContext());
            dialog.setTitle("Edit Tugas");

            // Membuat EditText untuk input
            final EditText input = new EditText(v.getContext());
            input.setText(list.get(position).getTitle());

            // Tambahkan padding agar EditText terlihat rapi di dalam dialog
            LinearLayout container = new LinearLayout(v.getContext());
            container.setOrientation(LinearLayout.VERTICAL);
            // Menghitung padding 24dp
            int padding = (int) (24 * v.getContext().getResources().getDisplayMetrics().density);
            container.setPadding(padding, 0, padding, 0);
            container.addView(input);
            dialog.setView(container); // Menggunakan LinearLayout sebagai View dialog

            dialog.setPositiveButton("Update", (d, w) -> {
                String newTitle = input.getText().toString();

                // Pastikan judul tidak kosong sebelum update
                if (newTitle.trim().isEmpty()) {
                    Toast.makeText(v.getContext(), "Tugas tidak boleh kosong", Toast.LENGTH_SHORT).show();
                    return;
                }

                ApiClient.getService().updateTodo(list.get(position).getId(), newTitle)
                        .enqueue(new Callback<BasicResponse>() {
                            @Override
                            public void onResponse(Call<BasicResponse> call, Response<BasicResponse> response) {
                                if (response.body() != null && response.body().status) {
                                    list.get(position).setTitle(newTitle);
                                    notifyItemChanged(position);
                                    Toast.makeText(v.getContext(), "Tugas berhasil diperbarui", Toast.LENGTH_SHORT).show();
                                } else {
                                    // Tambahkan pesan error jika ada
                                    String message = response.body() != null ? response.body().message : "Response null";
                                    Toast.makeText(v.getContext(), "Gagal mengupdate: " + message, Toast.LENGTH_SHORT).show();
                                }
                            }

                            @Override
                            public void onFailure(Call<BasicResponse> call, Throwable t) {
                                Toast.makeText(v.getContext(), "Error Update: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        });
            });

            dialog.setNegativeButton("Batal", null);
            dialog.show();
        });

        holder.btnDelete.setOnClickListener(v -> {
            // Mengganti AlertDialog standar dengan MaterialAlertDialogBuilder
            MaterialAlertDialogBuilder confirmDialog = new MaterialAlertDialogBuilder(v.getContext());
            confirmDialog.setTitle("Konfirmasi Hapus");
            confirmDialog.setMessage("Apakah Anda yakin ingin menghapus tugas '" + list.get(position).getTitle() + "'?");

            confirmDialog.setPositiveButton("Ya", (dialog, which) -> {
                // Proses hapus setelah dikonfirmasi
                ApiClient.getService().deleteTodo(list.get(position).getId())
                        .enqueue(new Callback<BasicResponse>() {
                            @Override
                            public void onResponse(Call<BasicResponse> call, Response<BasicResponse> response) {
                                if (response.body() != null && response.body().status) {
                                    Toast.makeText(v.getContext(), "Tugas berhasil dihapus", Toast.LENGTH_SHORT).show();
                                    list.remove(position);
                                    notifyItemRemoved(position);
                                    notifyItemRangeChanged(position, list.size());
                                } else {
                                    // Tambahkan pesan error jika ada
                                    String message = response.body() != null ? response.body().message : "Response null";
                                    Toast.makeText(v.getContext(), "Gagal menghapus: " + message, Toast.LENGTH_SHORT).show();
                                }
                            }

                            @Override
                            public void onFailure(Call<BasicResponse> call, Throwable t) {
                                Toast.makeText(v.getContext(), "Error Hapus: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        });
            });

            confirmDialog.setNegativeButton("Tidak", (dialog, which) -> {
                // Tidak melakukan apa-apa
            });

            confirmDialog.show();
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        TextView title;
        ImageView btnDelete;

        public ViewHolder(View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.txtTitle);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}