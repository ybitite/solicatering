package website.livingRoom.soliCatering.model.sharedPreferences;

import android.content.Context;
import android.content.SharedPreferences;

import website.livingRoom.soliCatering.R;
import website.livingRoom.soliCatering.utile.Helper;

public abstract class AppSharedPreferences{
    //FIELD
    /*DEFINED A SINGLETON, PREVENT MULTIPLE INSTANCES OF shared preferences OPENED AT THE SAME TIME.*/

    private static volatile AppSharedPreferences INSTANCE;

    private  static SharedPreferences sharedPreferences;

    private AppSharedPreferences() {
    }

    //methode to return instance of shared preferences
    public static AppSharedPreferences getInstance(){
        //CREATE NEW INSTANCE WZN IS IT NULL
        if(INSTANCE == null){
            synchronized (AppSharedPreferences.class){
                if (INSTANCE == null) {
                    //USE THE STRING VALUE OF THE RESOURCE AS FILE NAME, NOT THE GENERATED RESOURCE ID:
                    //THE ID CAN CHANGE FROM ONE BUILD TO ANOTHER AND THE SAVED CONTEUR WOULD BE LOST
                    sharedPreferences =
                            Helper.getContext().getSharedPreferences(Helper.getString(R.string.conteur_file_name), Context.MODE_PRIVATE);
                    INSTANCE = new AppSharedPreferences() {
                    };
                }
            }
        }
        return INSTANCE;
    }

    public SharedPreferences getSharedPreferences() {
        return sharedPreferences;
    }
}
