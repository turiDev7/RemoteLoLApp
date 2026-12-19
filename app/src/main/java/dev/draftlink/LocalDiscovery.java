package dev.draftlink;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InterfaceAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;

final class LocalDiscovery {
    // Limit unicast discovery to the local subnet and at most one /24 per interface.
    static List<InetAddress> neighbors(InterfaceAddress local){
        return neighbors(local.getAddress(),local.getNetworkPrefixLength());
    }
    static List<InetAddress> neighbors(InetAddress address,int prefix){
        List<InetAddress> result=new ArrayList<>();
        if(!(address instanceof Inet4Address) || !address.isSiteLocalAddress() || prefix<0 || prefix>30)return result;
        byte[] bytes=address.getAddress();
        int host=bytes[3]&255;
        int size=1 << (32-Math.max(24,prefix));
        int base=host & ~(size-1);
        for(int i=base+1;i<base+size-1;i++){
            if(i==host)continue;
            bytes[3]=(byte)i;
            try{result.add(InetAddress.getByAddress(bytes));}catch(UnknownHostException ignored){}
        }
        return result;
    }
    private LocalDiscovery(){}
}
