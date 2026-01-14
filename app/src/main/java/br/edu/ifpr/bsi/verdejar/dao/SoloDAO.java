package br.edu.ifpr.bsi.verdejar.dao;

import android.app.Activity;

import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.List;
import java.util.UUID;

import br.edu.ifpr.bsi.verdejar.helpers.DatabaseHelper;
import br.edu.ifpr.bsi.verdejar.model.Solo;

public class SoloDAO {

    private DatabaseHelper helper;
    private CollectionReference reference;

    public SoloDAO(Activity context) {
        helper = new DatabaseHelper(context);
        reference = helper.getDataBase().collection("Solo");
    }

    public Task<Void> inserirAtualizar(Solo solo) {
        if (solo.get_ID() == null || solo.get_ID().equals(""))
            solo.set_ID(UUID.randomUUID().toString());
        return helper.inserirAtualizar(reference.document(solo.get_ID()), solo);
    }

    public Task<DocumentSnapshot> get(Solo solo) {
        return helper.get(reference.document(solo.get_ID() + ""));
    }

    public Task<DocumentSnapshot> get(String _ID) {
        return helper.get(reference.document(_ID + ""));
    }

    public Task<QuerySnapshot> getAll() {
        return helper.getAll(reference);
    }

    public Task<QuerySnapshot> getAll(List<String> _IDs) {
        return helper.getQuery(reference
                .orderBy("descricao")
                .whereIn("_ID", _IDs));
    }

}
