package br.edu.ifpr.bsi.verdejar.dao;

import android.app.Activity;

import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.List;
import java.util.UUID;

import br.edu.ifpr.bsi.verdejar.helpers.DatabaseHelper;
import br.edu.ifpr.bsi.verdejar.model.Servico;

public class ServicoDAO {

    private DatabaseHelper helper;
    private CollectionReference reference;

    public ServicoDAO(Activity context) {
        helper = new DatabaseHelper(context);
        reference = helper.getDataBase().collection("Servico");
    }

    public Task<Void> inserirAtualizar(Servico servico) {
        if (servico.get_ID() == null || servico.get_ID().equals(""))
            servico.set_ID(UUID.randomUUID().toString());
        return helper.inserirAtualizar(reference.document(servico.get_ID()), servico);
    }

    public Task<DocumentSnapshot> get(Servico servico) {
        return helper.get(reference.document(servico.get_ID() + ""));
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
