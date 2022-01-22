package net.sf.jremoterun.utilities.nonjdk.idea.classpathhook


import groovy.transform.CompileStatic
import net.sf.jremoterun.utilities.JrrClassUtils
import net.sf.jremoterun.utilities.javaonly.InitInfo

import java.util.logging.Level
import java.util.logging.Logger

@CompileStatic
class JavaClassPathHook  {
    private static final Logger log = JrrClassUtils.getJdkLogForCurrentClass();


    public static InitInfo initInfo = new InitInfo(JrrClassUtils.getCurrentClass())

    static void installBothHooks() {
        if (initInfo.isInited()) {
            log.info "already inited"
        } else {
            initInfo.setInited()
            try {
                JavaClassPathHookV2.installHook()
            } catch (Exception e) {
                log.log(Level.SEVERE, "failed do hook", e)
                net.sf.jremoterun.utilities.JrrUtilitiesShowE.showException("failed do hook", e)
            }
            JavaStartConfigHook.installHook()
        }
    }

}
