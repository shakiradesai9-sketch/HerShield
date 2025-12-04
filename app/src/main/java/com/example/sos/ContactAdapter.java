package com.example.sos;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ContactAdapter extends RecyclerView.Adapter<ContactAdapter.ContactViewHolder> {

    private List<Contact> contactList;

    public ContactAdapter(List<Contact> contactList) {
        this.contactList = contactList;
    }

    @NonNull
    @Override
    public ContactViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // This inflates the layout for each row of the list.
        // It uses item_contact.xml, which you have already created.
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_contact, parent, false);
        return new ContactViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ContactViewHolder holder, int position) {
        // Get the data for the current row
        Contact contact = contactList.get(position);
        // Set the text for the name and number TextViews
        holder.tvContactName.setText(contact.getName());
        holder.tvContactNumber.setText(contact.getNumber());
    }

    @Override
    public int getItemCount() {
        // Return the total number of items in the list
        return contactList.size();
    }

    // This inner class holds the views for a single row
    public static class ContactViewHolder extends RecyclerView.ViewHolder {
        TextView tvContactName, tvContactNumber;

        public ContactViewHolder(@NonNull View itemView) {
            super(itemView);
            // Find the TextViews from the item_contact.xml layout
            tvContactName = itemView.findViewById(R.id.tv_contact_name);
            tvContactNumber = itemView.findViewById(R.id.tv_contact_number);
        }
    }
}
