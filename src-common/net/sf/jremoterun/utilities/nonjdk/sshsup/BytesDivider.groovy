package net.sf.jremoterun.utilities.nonjdk.sshsup

import groovy.transform.CompileStatic

@CompileStatic
enum BytesDivider {
    bytes(0),
    kb(1),
    mb(2),
    gb(3),
    tb(4),
//    bytes(1),
//    kb(1_000),
//    mb(1_000_000),
//    gb(1_000_000_000),
//    tb(1_000_000_000_000),
    //pb(1_000_000_000_000_000),
    ;

    public long dividerMachine
    public long divider
    public int dividerInt
    public byte powerBy
    public long dividerBy1000

    BytesDivider(int divider1) {
        powerBy = (byte) divider1
        long dividerMachine1 = 1024
        long dividerStd = 1000

        divider=1
        dividerMachine=1
        for(int i=0;i<divider1;i++){
            dividerMachine *= dividerMachine1
            divider *= dividerStd
        }

//        System.out.println(name() + " Divider: " + divider)
//        dividerMachine= dividerMachine1^divider1
//        divider = divider1
        dividerInt = (int) divider
        dividerBy1000 = divider * 1000
    }

    long multBy(long by1) {
        return divider * by1
    }
}
