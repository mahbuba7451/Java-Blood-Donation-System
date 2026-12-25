import java.util.*;
import java.nio.file.*;
import java.io.*;
import java.nio.charset.StandardCharsets;

public class Analytics {
    final DataStore store;
    final boolean admin;
    final String email;
    public Analytics(DataStore store,boolean admin,String email){this.store=store;this.admin=admin;this.email=email;}
    boolean visible(BloodRequest r){return admin||email.equals(r.requesterEmail);}
    int available(BloodGroup group){
        int n=0;for(Donor d:store.donors)if(d.availability==Availability.Available&&(group==null||d.bloodGroup==group))n++;return n;
    }
    int allDonors(BloodGroup group){int n=0;for(Donor d:store.donors)if(group==null||d.bloodGroup==group)n++;return n;}
    int requests(RequestStatus status,BloodGroup group){
        int n=0;for(BloodRequest r:store.requests)if(visible(r)&&(status==null||r.status==status)&&(group==null||r.bloodGroup==group))n++;return n;
    }
    int requested(BloodGroup group){
        int n=0;for(BloodRequest r:store.requests)if(visible(r)&&r.status!=RequestStatus.Cancelled&&(group==null||r.bloodGroup==group))n+=r.quantity;return n;
    }
    int allocated(BloodGroup group){
        int n=0;for(BloodRequest r:store.requests)if(visible(r)&&r.status!=RequestStatus.Cancelled&&(group==null||r.bloodGroup==group))n+=store.allocated(r.id);return n;
    }
    int outstanding(BloodGroup group){
        int n=0;for(BloodRequest r:store.requests)if(visible(r)&&(r.status==RequestStatus.Pending||r.status==RequestStatus.Matched)&&(group==null||r.bloodGroup==group))n+=store.remaining(r);return n;
    }
    int unmatched(){
        int n=0;for(BloodRequest r:store.requests)if(visible(r)&&(r.status==RequestStatus.Pending||r.status==RequestStatus.Matched)&&store.remaining(r)>0&&available(r.bloodGroup)==0)n++;return n;
    }
    int rate(BloodGroup group){int q=requested(group);return q==0?0:Math.min(100,(int)Math.round(allocated(group)*100.0/q));}

    // Report contains aggregate counts only, not patient or donor contact details.
    void export(Path path,BloodGroup filter)throws IOException{
        if(!admin)throw new IllegalArgumentException("Administrator permission required.");
        try(BufferedWriter out=Files.newBufferedWriter(path,StandardCharsets.UTF_8)){
            out.write("Blood group,Total donors,Available donors,Pending requests,Matched requests,Completed requests,Requested units,Allocated units,Outstanding units\n");
            for(BloodGroup g:BloodGroup.values())if(filter==null||g==filter){
                out.write(g+","+allDonors(g)+","+available(g)+","+requests(RequestStatus.Pending,g)+","+
                    requests(RequestStatus.Matched,g)+","+requests(RequestStatus.Completed,g)+","+requested(g)+","+allocated(g)+","+outstanding(g)+"\n");
            }
        }
    }
}
