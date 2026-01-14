package br.edu.ifpr.bsi.verdejar.controller;

import android.Manifest;
import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.content.IntentSender;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.common.api.CommonStatusCodes;
import com.google.android.gms.common.api.ResolvableApiException;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.LocationSettingsResponse;
import com.google.android.gms.location.LocationSettingsStates;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.snackbar.BaseTransientBottomBar;
import com.google.android.material.snackbar.Snackbar;
import com.stepstone.stepper.Step;
import com.stepstone.stepper.StepperLayout;
import com.stepstone.stepper.VerificationError;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import br.edu.ifpr.bsi.verdejar.R;
import br.edu.ifpr.bsi.verdejar.helpers.ViewModelsHelper;
import br.edu.ifpr.bsi.verdejar.dialogs.DialogEndereco;
import br.edu.ifpr.bsi.verdejar.model.Localizacao;
import butterknife.ButterKnife;
import cn.pedant.SweetAlert.SweetAlertDialog;
import permissions.dispatcher.NeedsPermission;
import permissions.dispatcher.OnNeverAskAgain;
import permissions.dispatcher.OnPermissionDenied;
import permissions.dispatcher.OnShowRationale;
import permissions.dispatcher.PermissionRequest;
import permissions.dispatcher.RuntimePermissions;

@RuntimePermissions
public class FragmentSolicitacaoLocalizacao extends Fragment implements Step,
        OnFailureListener, OnSuccessListener<LocationSettingsResponse> {

    public static final int RC_LOCAL = 111;

    private GoogleMap map_view;
    private Marker map_marker;
    private ViewModelsHelper viewModel;
    private StepperLayout stepperLayout;

    public FragmentSolicitacaoLocalizacao() {
        super();
    }

    public FragmentSolicitacaoLocalizacao(StepperLayout stepperLayout) {
        super();
        this.stepperLayout = stepperLayout;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_solicitacao_localizacao, container, false);
        ButterKnife.bind(this, view);
        viewModel = new ViewModelProvider(getActivity(), new ViewModelProvider.NewInstanceFactory()).get(ViewModelsHelper.class);
        initMap();
        return view;
    }

    @NeedsPermission({Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION})
    public void updateLocation() {
        map_view.setMyLocationEnabled(true);
        map_view.getUiSettings().setMyLocationButtonEnabled(true);
        LocationSettingsRequest.Builder builder = new LocationSettingsRequest.Builder()
                .addLocationRequest(LocationRequest.create()
                        .setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY)
                        .setInterval(2000)
                        .setFastestInterval(2000));
        LocationServices
                .getSettingsClient(getActivity())
                .checkLocationSettings(builder.build())
                .addOnSuccessListener(getActivity(), this)
                .addOnFailureListener(getActivity(), this);
    }

    @Override
    public void onSuccess(LocationSettingsResponse locationSettingsResponse) {
        LocationSettingsStates status = locationSettingsResponse.getLocationSettingsStates();
        if (status.isLocationPresent()) {
            FusedLocationProviderClient locationProvider = LocationServices.getFusedLocationProviderClient(getActivity());
            locationProvider.getLastLocation().addOnSuccessListener(getActivity(), location -> {
                if (location != null) {
                    map_view.moveCamera(CameraUpdateFactory
                            .newLatLngZoom(new LatLng(location.getLatitude(), location.getLongitude()), 17f));
                }
            });
        }
    }

    @Override
    public void onFailure(@NonNull Exception e) {
        int statusCode = ((ApiException) e).getStatusCode();
        if (statusCode == CommonStatusCodes.RESOLUTION_REQUIRED)
            try {
                ResolvableApiException resolvable = (ResolvableApiException) e;
                startIntentSenderForResult(resolvable.getResolution().getIntentSender(),
                        RC_LOCAL,
                        null,
                        0,
                        0,
                        0,
                        null);
            } catch (IntentSender.SendIntentException sendEx) {
            }
    }

    public void initMap() {
        SupportMapFragment mapFragment = (SupportMapFragment) this.getChildFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(googleMap -> {
            map_view = googleMap;
            map_view.setMapType(GoogleMap.MAP_TYPE_NORMAL);
            map_view.moveCamera(CameraUpdateFactory
                    .newLatLngZoom(new LatLng(-26.484335, -51.991754), 17f));

            map_view.setOnMapClickListener(latLng -> {
                map_view.clear();
                map_marker = map_view.addMarker(new MarkerOptions()
                        .position(latLng)
                        .title(getString(R.string.str_marcador_posicionado))
                        .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_ORANGE)));
                if (viewModel != null && viewModel.getObjetoSolicitacao() != null && viewModel.getObjetoSolicitacao().getLocalizacao() != null)
                    viewModel.getObjetoSolicitacao().getLocalizacao().setConfirmada(false);
            });

            map_view.setOnMyLocationClickListener(location -> {
                map_view.clear();
                map_marker = map_view.addMarker(new MarkerOptions()
                        .position(new LatLng(location.getLatitude(), location.getLongitude()))
                        .title(getString(R.string.str_marcador_posicionado))
                        .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_ORANGE)));
            });

            map_view.setOnMyLocationButtonClickListener(() -> {
                FragmentSolicitacaoLocalizacaoPermissionsDispatcher.updateLocationWithPermissionCheck(this);
                return true;
            });
            FragmentSolicitacaoLocalizacaoPermissionsDispatcher.updateLocationWithPermissionCheck(this);
        });
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == Activity.RESULT_OK) {
            switch (requestCode) {
                case RC_LOCAL:
                    FragmentSolicitacaoLocalizacaoPermissionsDispatcher.updateLocationWithPermissionCheck(this);
                    break;
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        FragmentSolicitacaoLocalizacaoPermissionsDispatcher.onRequestPermissionsResult(this, requestCode, grantResults);
    }

    @OnShowRationale({Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION})
    public void showRationale(PermissionRequest request) {
        new SweetAlertDialog(getActivity(), SweetAlertDialog.WARNING_TYPE)
                .setContentText(getString(R.string.str_rationale))
                .setCancelButton(R.string.str_cancelar, Dialog::dismiss)
                .setConfirmButton(R.string.str_confirmar, sweetAlertDialog -> {
                    request.proceed();
                    sweetAlertDialog.dismiss();
                })
                .show();
    }

    @OnPermissionDenied({Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION})
    public void onPermissionDenied() {
        FragmentSolicitacaoLocalizacaoPermissionsDispatcher.updateLocationWithPermissionCheck(this);
    }

    @OnNeverAskAgain({Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION})
    public void onNeverAskAgain() {
        new SweetAlertDialog(getActivity(), SweetAlertDialog.WARNING_TYPE)
                .setContentText(getString(R.string.str_never_ask_gps))
                .setCancelButton(R.string.str_cancelar, Dialog::dismiss)
                .setConfirmButton(R.string.str_confirmar, sweetAlertDialog -> {
                    Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    Uri uri = Uri.fromParts("package", getActivity().getPackageName(), null);
                    intent.setData(uri);
                    sweetAlertDialog.dismiss();
                    startActivity(intent);
                })
                .show();
    }

    @Nullable
    @Override
    public VerificationError verifyStep() {
        if (map_marker == null || map_marker.getPosition() == null)
            return new VerificationError(getString(R.string.str_local_nao_informado));
        if (viewModel.getObjetoSolicitacao().getLocalizacao() == null || !viewModel.getObjetoSolicitacao().getLocalizacao().isConfirmada()) {
            new DialogEndereco(new Localizacao(map_marker.getPosition()), stepperLayout).show(getChildFragmentManager(), "EnderecoDialog");
            return new VerificationError("");
        }
        return null;
    }


    @Override
    public void onError(@NonNull VerificationError error) {
        if (!error.getErrorMessage().trim().equals(""))
            Snackbar.make(getView(), error.getErrorMessage(), BaseTransientBottomBar.LENGTH_LONG)
                    .setBackgroundTint(getResources().getColor(R.color.ms_errorColor))
                    .setTextColor(getResources().getColor(R.color.ms_white))
                    .show();
    }

    @Override
    public void onSelected() {

    }
}
