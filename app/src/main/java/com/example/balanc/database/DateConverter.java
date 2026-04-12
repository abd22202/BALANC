package com.example.balanc.database;

import androidx.room.TypeConverter;

import java.util.Date;

public class DateConverter {
    @TypeConverter
    public static Date fromDate (Long milliseconds){
        if (milliseconds != null )
            return new Date(milliseconds);
        return null ;


    }

    @TypeConverter
    public static Long fromDate ( Date date){
        if (date != null )
            return date.getTime();
        return null ;


    }

}