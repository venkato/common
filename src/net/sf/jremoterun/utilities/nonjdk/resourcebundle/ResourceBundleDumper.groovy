package net.sf.jremoterun.utilities.nonjdk.resourcebundle

import groovy.transform.CompileStatic;
import net.sf.jremoterun.utilities.JrrClassUtils
import net.sf.jremoterun.utilities.nonjdk.store.configloader.a2.TextConfigLoader
import net.sf.jremoterun.utilities.nonjdk.timer.simple1.PeriodicTaskSimple;

import java.util.logging.Logger;

@CompileStatic
class ResourceBundleDumper extends PeriodicTaskSimple {
    private static final Logger log = JrrClassUtils.getJdkLogForCurrentClass();

    public TextConfigLoader textConfigLoader

    public ResourceBundleDumperLoader resourceBundleDumperLoader

    ResourceBundleDumper(long sleepTime, File f, int rotateCount) {
        super(sleepTime, ResourceBundleDumper.getSimpleName())
        this.textConfigLoader = new TextConfigLoader(f, rotateCount)
    }

    ResourceBundleDumper(long sleepTime, TextConfigLoader textConfigLoader) {
        super(sleepTime, ResourceBundleDumper.getSimpleName())
        this.textConfigLoader = textConfigLoader
    }

    @Override
    void doJob() {
        dumpDataIfinited()
    }

    boolean dumpDataIfinited() {
        if (isInited()) {
            return dumpData()
        }
        return false
    }

    boolean dumpData() {
        List<String> sort1 = ResourceBundleLoader.instance.loadResolved.sort()
        if (sort1.size() == 0) {
            log.info "no bundles loaded"
            return false
        } else {
            textConfigLoader.saveIfNeeded(sort1.join('\n'))
            return true
        }
    }

    boolean isInited() {
        return ResourceBundleLoader.inited
    }

    void loadDataFromFile() {
        loadDataFromFileImpl(textConfigLoader.latestFile)
    }

    void loadDataFromFileImpl(File f) {
        resourceBundleDumperLoader = new ResourceBundleDumperLoader(textConfigLoader.latestFile)
        resourceBundleDumperLoader.loadDataFromFileIfCan()
    }


}
