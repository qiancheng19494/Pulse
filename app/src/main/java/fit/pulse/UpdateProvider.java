package fit.pulse;
import android.content.*;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.database.*;
import java.io.*;
public final class UpdateProvider extends ContentProvider {
    public boolean onCreate(){return true;}
    private File file(Uri uri){
        if(!"/verified.apk".equals(uri.getPath()))throw new SecurityException();
        return new File(getContext().getCacheDir(),"verified.apk");
    }
    public ParcelFileDescriptor openFile(Uri uri,String mode)throws FileNotFoundException{
        if(!"r".equals(mode))throw new SecurityException();
        return ParcelFileDescriptor.open(file(uri),ParcelFileDescriptor.MODE_READ_ONLY);
    }
    public String getType(Uri u){return "application/vnd.android.package-archive";}
    public Cursor query(Uri u,String[] p,String s,String[] a,String o){
        File f=file(u);
        MatrixCursor c=new MatrixCursor(new String[]{"_display_name","_size"});
        c.addRow(new Object[]{"Pulse.apk",f.length()});return c;
    }
    public int delete(Uri u,String s,String[] a){throw new UnsupportedOperationException();}
    public int update(Uri u,ContentValues v,String s,String[] a){throw new UnsupportedOperationException();}
    public Uri insert(Uri u,ContentValues v){throw new UnsupportedOperationException();}
}
