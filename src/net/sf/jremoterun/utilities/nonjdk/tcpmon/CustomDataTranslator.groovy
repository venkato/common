package net.sf.jremoterun.utilities.nonjdk.tcpmon

import groovy.transform.CompileStatic

@CompileStatic
interface CustomDataTranslator {

    String translate(TcpMonTextArea socketRR,String data);


}
