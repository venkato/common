package net.sf.jremoterun.utilities.nonjdk.resourcebundle

import groovy.transform.CompileStatic
import net.sf.jremoterun.utilities.JrrClassUtils
import net.sf.jremoterun.utilities.nonjdk.store.configloader.a2.TextConfigLoader

import java.util.logging.Logger

@CompileStatic
class ResourceBundleDumperLoader {
    private static final Logger log = JrrClassUtils.getJdkLogForCurrentClass();

    public File f;

    public List<String> loadedFine = []
    public List<String> loadedFailed = []
    public List<String> linesFromFile

    ResourceBundleDumperLoader(File f) {
        this.f = f
    }

    void loadDataFromFileIfCan() {
        if (f.exists()) {
            loadDataFromFileImpl()
        } else {
            log.info "file ${f} not found"
        }
    }

    void loadDataFromFileImpl() {
        File file11 = f
        linesFromFile = file11.readLines()
        linesFromFile.each {
            if (loadOneBundle(it)) {
                loadedFine.add(it)
            } else {
                loadedFailed.add(it)
            }
        }
        log.info "loaded fine ${loadedFine.size()} : loaded failed ${loadedFailed.size()} : ${loadedFailed.join('\n')}"
    }

    boolean loadOneBundle(String bundleName) {
        try {
            ResourceBundle bundle1 = ResourceBundle.getBundle(bundleName)
            if (bundle1 == null) {
                log.warn "bundle ${bundleName} is null"
                return false
            }
            return true
        } catch (Throwable e) {
            onException(bundleName, e)
            return false
        }
    }

    void onException(String bundleName, Throwable e) {
        log.warn("failed to load bundle ${bundleName}", e)
    }


}
