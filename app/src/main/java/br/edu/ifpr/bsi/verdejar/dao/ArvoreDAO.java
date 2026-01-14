package br.edu.ifpr.bsi.verdejar.dao;

import android.app.Activity;

import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.List;
import java.util.UUID;

import br.edu.ifpr.bsi.verdejar.helpers.DatabaseHelper;
import br.edu.ifpr.bsi.verdejar.model.Arvore;

public class ArvoreDAO {

    private DatabaseHelper helper;
    private CollectionReference reference;

    public ArvoreDAO(Activity context) {
        helper = new DatabaseHelper(context);
        reference = helper.getDataBase().collection("Arvore");
    }

    public Task<Void> inserirAtualizar(Arvore arvore) {
        if (arvore.get_ID() == null || arvore.get_ID().equals(""))
            arvore.set_ID(UUID.randomUUID().toString());
        return helper.inserirAtualizar(reference.document(arvore.get_ID()), arvore);
    }

    public Task<DocumentSnapshot> get(Arvore arvore) {
        return helper.get(reference.document(arvore.get_ID() + ""));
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
