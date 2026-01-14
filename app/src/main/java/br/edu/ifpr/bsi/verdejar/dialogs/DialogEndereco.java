package br.edu.ifpr.bsi.verdejar.dialogs;

import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.lifecycle.ViewModelStoreOwner;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.mobsandgeeks.saripaar.ValidationError;
import com.mobsandgeeks.saripaar.Validator;
import com.mobsandgeeks.saripaar.annotation.Length;
import com.mobsandgeeks.saripaar.annotation.NotEmpty;
import com.stepstone.stepper.StepperLayout;

import java.util.List;
import java.util.Locale;

import br.edu.ifpr.bsi.verdejar.R;
import br.edu.ifpr.bsi.verdejar.helpers.ViewModelsHelper;
import br.edu.ifpr.bsi.verdejar.model.Localizacao;
import br.edu.ifpr.bsi.verdejar.model.Solicitacao;
import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class DialogEndereco extends BottomSheetDialogFragment implements View.OnClickListener, Validator.ValidationListener {

    private Localizacao localizacao;
    private Validator validador;
    private ViewModelsHelper viewModel;
    private StepperLayout stepperLayout;

    public DialogEndereco(Localizacao localizacao, StepperLayout stepperLayout) {
        super();
        this.localizacao = localizacao;
        this.stepperLayout = stepperLayout;
    }

    @Override
    public void onStart() {
        super.onStart();
        Window window = getDialog().getWindow();
        WindowManager.LayoutParams windowParams = window.getAttributes();
        windowParams.flags = WindowManager.LayoutParams.FLAG_DIM_BEHIND;
        window.setAttributes(windowParams);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_endereco, container, false);
        ButterKnife.bind(this, view);
        validador = new Validator(this);
        validador.setValidationListener(this);
        initDialog();
        return view;
    }

    private void initDialog() {
        try {

            Geocoder geocoder = new Geocoder(getActivity(), Locale.getDefault());
            Address endereco = geocoder.getFromLocation(localizacao.getLatitude(), localizacao.getLongitude(), 1).get(0);

            localizacao.setEndereco(endereco.getAddressLine(0));

        } catch (Exception ex) {
            localizacao.setEndereco("");
        } finally {
            edtEndereco.setText(localizacao.getEndereco());
            edtReferencia.setText(localizacao.getReferencia());
        }

    }

    @OnClick(R.id.bt_confirmar)
    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.bt_confirmar:
                validador.validate();
                break;
        }
    }

    @Override
    public void onValidationFailed(List<ValidationError> errors) {
        for (ValidationError error : errors) {
            String mensagem = error.getCollatedErrorMessage(getActivity());
            switch (error.getView().getId()) {
                case R.id.edt_referencia:
                    edlReferencia.setError(mensagem);
                    break;
                case R.id.edt_endereco:
                    edlEndereco.setError(mensagem);
                    break;
            }
        }
    }

    @Override
    public void onValidationSucceeded() {
        localizacao.setConfirmada(true);
        localizacao.setEndereco(edtEndereco.getText().toString());
        localizacao.setReferencia(edtReferencia.getText().toString());
        viewModel = new ViewModelProvider((ViewModelStoreOwner) getActivity(), new ViewModelProvider.NewInstanceFactory()).get(ViewModelsHelper.class);
        Solicitacao solicitacao = viewModel.getObjetoSolicitacao();
        solicitacao.setLocalizacao(localizacao);
        viewModel.postSolicitacao(solicitacao);
        stepperLayout.proceed();
        dismiss();
    }


    @BindView(R.id.edl_referencia)
    TextInputLayout edlReferencia;

    @BindView(R.id.edl_endereco)
    TextInputLayout edlEndereco;

    @BindView(R.id.edt_referencia)
    TextInputEditText edtReferencia;

    @NotEmpty(message = "Campo obrigatório.", trim = true)
    @Length(min = 8, message = "O endereço deve ser completo.")
    @BindView(R.id.edt_endereco)
    TextInputEditText edtEndereco;

    @BindView(R.id.bt_confirmar)
    MaterialButton btConfirmar;
}
