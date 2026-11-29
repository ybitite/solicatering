package website.livingRoom.soliCatering.utile;

import android.view.View;

import androidx.annotation.NonNull;
import androidx.databinding.BaseObservable;
import androidx.databinding.Bindable;
import androidx.databinding.Observable;
import androidx.databinding.PropertyChangeRegistry;
import androidx.room.Ignore;

import website.livingRoom.soliCatering.BR;

public class FormulaireEtat extends BaseObservable {

    //STATIC FIELD FOR EXPRESSION VALIDATION RESULT
    @Ignore
    public static boolean NOM_OK = false;
    @Ignore
    public static boolean PRENOM_OK = false;
    @Ignore
    public static boolean RUE_OK = false;
    @Ignore
    public static boolean NUMERO_RUE_OK = false;
    @Ignore
    public static boolean CODE_POSTAL_OK = false;
    @Ignore
    public static boolean VILLE_OK = false;
    @Ignore
    public static boolean EMAIL_OK = false;
    @Ignore
    public static boolean NUM_TEL_OK = false;
    @Ignore
    public static boolean DATE_LVR_OK = false;
    @Ignore
    public static boolean HEURE_LVR_OK = false;
    @Ignore
    public static boolean REMARQUE_OK = true;
    @Ignore
    public static boolean NOMBRE_OK = false;
    @Ignore
    public static boolean ALL_EXPRESSION_VALID = false;

    //VARIABLE TO DETERMINE VISIBILITY FROM ALL RESULT
    @Ignore
    protected int visibilityError = View.GONE;

    //STRING BUILDER TO CONTAIN ERROR MESSAGE
    @Ignore
    StringBuilder errorBuilder;

    //TO OBSERVE CHANGE
    @Ignore
    protected final PropertyChangeRegistry callbacks;

    //CONSTRUCTOR
    public FormulaireEtat() {
        errorBuilder = new StringBuilder();
        callbacks = new PropertyChangeRegistry();
    }

    /*PROPRIETY BINDABLE TO UPDATE ERROR MESSAGE TEXT*/
    @Bindable
    public String getErrorMessage() {
        return errorBuilder.toString();
    }

    /*PROPRIETY BINDABLE TO UPDATE ERROR MESSAGE VISIBILITY*/
    @Bindable
    public int getVisibilityError() {
        return visibilityError;
    }

    public void setVisibilityError(int visibilityError) {
        this.visibilityError = visibilityError;
        notifyPropertyChanged(BR.visibilityError);
    }

    /*SHOW AN ERROR THAT DOES NOT COME FROM ONE FIELD (FOR EXAMPLE THE DELIVERY NOTICE)*/
    public void afficherErreur(String message) {
        errorBuilder = new StringBuilder(message);
        setVisibilityError(View.VISIBLE);
        notifyPropertyChanged(BR.errorMessage);
    }

    /*RESET THE VALIDATION RESULTS FOR A NEW FORM.
     THE RESULTS ARE STATIC: WITHOUT THIS RESET THE FLAGS OF THE PREVIOUS ORDER STAYED TRUE, SO A
     SECOND ORDER COULD BE SENT WITH EMPTY FIELDS (NullPointerException ON getNomPrenom, ORDER LOST)*/
    public static void resetEtatFormulaire() {
        NOM_OK = false;
        PRENOM_OK = false;
        RUE_OK = false;
        NUMERO_RUE_OK = false;
        CODE_POSTAL_OK = false;
        VILLE_OK = false;
        EMAIL_OK = false;
        NUM_TEL_OK = false;
        DATE_LVR_OK = false;
        HEURE_LVR_OK = false;
        //THE REMARK IS OPTIONAL: AN EMPTY REMARK IS VALID
        REMARQUE_OK = true;
        NOMBRE_OK = false;
        ALL_EXPRESSION_VALID = false;
    }

    //OVERRIDE METHODE
    @Override
    public void addOnPropertyChangedCallback(@NonNull Observable.OnPropertyChangedCallback callback) {
        callbacks.add(callback);
    }

    @Override
    public void removeOnPropertyChangedCallback(@NonNull Observable.OnPropertyChangedCallback callback) {
        callbacks.remove(callback);
    }

    /*NOTIFIES OBSERVERS THAT ALL PROPERTIES OF THIS INSTANCE HAVE CHANGED.*/
    public void notifyPropertyChanged(int fieldId) {
        callbacks.notifyCallbacks(this, fieldId, null);
    }


    /* FIND IF ALL EXPRESSION ARE VALID*/
    public boolean checkAllExpression() {
        //SOMME LOGIC OF ALL RESULT
        ALL_EXPRESSION_VALID = NOM_OK && PRENOM_OK && RUE_OK && NUMERO_RUE_OK && CODE_POSTAL_OK
                && VILLE_OK && EMAIL_OK && NUM_TEL_OK && DATE_LVR_OK && HEURE_LVR_OK && REMARQUE_OK && NOMBRE_OK;

        //BUILD ERROR MESSAGE
        errorBuilder = ErrorBuilder.buildErrorMessage();

        //UPDATE VISIBILITY OF ERROR TEXT VIEW
        updateVisibilityError();

        return ALL_EXPRESSION_VALID;
    }

    /*METHODE TO UPDATE VISIBILITY OF ERROR TEXT VIEW*/
    void updateVisibilityError() {
        //IF TRU HIDE ERROR MESSAGE
        if (ALL_EXPRESSION_VALID) setVisibilityError(View.GONE);
            //ELSE SHOW ERROR MESSAGE
        else setVisibilityError(View.VISIBLE);
        //NOTIFY CHANGE
        notifyPropertyChanged(BR.errorMessage);

    }
}
