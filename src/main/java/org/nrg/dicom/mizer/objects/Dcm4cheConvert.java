package org.nrg.dicom.mizer.objects;

import org.dcm4che2.data.DicomObject;
import org.dcm4che2.io.DicomInputStream;
import org.dcm4che2.io.StopTagInputHandler;
import org.dcm4che3.data.Attributes;
import org.dcm4che3.data.Sequence;
import org.dcm4che3.data.Tag;
import org.dcm4che3.data.UID;
import org.dcm4che3.data.VR;
import org.dcm4che3.io.DicomOutputStream;
import org.dcm4che3.util.UIDUtils;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

public class Dcm4cheConvert {

    private Dcm4cheConvert() {

    }

    public static DicomObject toDcm4che2DicomObject(Attributes attrs) throws Exception {
        String sopClassUID = attrs.getString(Tag.SOPClassUID);
        String sopInstanceUID = attrs.getString(Tag.SOPInstanceUID);

        if (sopClassUID == null) {
            attrs.setString(Tag.SOPClassUID, VR.UI, UID.SecondaryCaptureImageStorage);
        }
        if (sopInstanceUID == null) {
            attrs.setString(Tag.SOPInstanceUID, VR.UI, UIDUtils.createUID());
        }

        // Step 1: Serialize dcm4che3 Attributes into byte[]
        String tsuid = UID.ExplicitVRLittleEndian;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (DicomOutputStream dos = new DicomOutputStream(baos,  tsuid)) {
            Attributes fmi = attrs.createFileMetaInformation(tsuid);

            dos.writeDataset(fmi, attrs);
        }

        // Step 2: Read back as dcm4che2 DicomObject
        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        try (DicomInputStream dis = new DicomInputStream(bais)) {
            dis.setHandler(new StopTagInputHandler(Tag.PixelData));
            return dis.readDicomObject();
        }
    }

    public static Attributes toDcm4che3Attributes(DicomObject dicomObject) throws Exception {
        String sopClassUID = dicomObject.getString(org.dcm4che2.data.Tag.SOPClassUID);
        String sopInstanceUID = dicomObject.getString(org.dcm4che2.data.Tag.SOPInstanceUID);
        if (sopClassUID == null) {
            sopClassUID = UID.SecondaryCaptureImageStorage;
            dicomObject.putString(org.dcm4che2.data.Tag.SOPClassUID, org.dcm4che2.data.VR.UI, sopClassUID);
        }
        if (sopInstanceUID == null) {
            sopInstanceUID = UIDUtils.createUID();
            dicomObject.putString(org.dcm4che2.data.Tag.SOPInstanceUID, org.dcm4che2.data.VR.UI, sopInstanceUID);
        }

        dicomObject.initFileMetaInformation(UID.ImplicitVRLittleEndian);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (org.dcm4che2.io.DicomOutputStream dos = new org.dcm4che2.io.DicomOutputStream(baos)) {
            dos.writeDicomFile(dicomObject);
        }

        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        try (org.dcm4che3.io.DicomInputStream dis = new org.dcm4che3.io.DicomInputStream(bais)) {
            return dis.readDataset(-1, -1);
        }
    }

    public static String[] getNestedStrings(Attributes root, int[] tagPath) {
        if (tagPath == null || tagPath.length == 0)
            return null;

        if (tagPath.length == 1) {
            String s = root.getString(tagPath[0]);
            return new String[]{s};
        }

        Attributes current = root;

        for (int i = 0; i < tagPath.length - 1; i++) {
            int tag = tagPath[i];

            if ((i + 1) < tagPath.length && isItemIndex(tagPath[i + 1])) {
                int itemIndex = tagPath[i + 1];
                Sequence seq = current.getSequence(tag);
                if (seq == null || itemIndex >= seq.size())
                    return null;
                current = seq.get(itemIndex);
                i++; // skip the index
            } else {
                // 非法路径
                return null;
            }
        }

        int finalTag = tagPath[tagPath.length - 1];
        return current.getStrings(finalTag);
    }

    private static boolean isItemIndex(int tag) {
        return tag < 0x00080000; // 非法 DICOM tag，判定为 item index
    }

    public static Attributes getNestedAttributes(Attributes attrs, int[] tagPath) {
        Attributes current = attrs;

        for (int i = 0; i < tagPath.length - 1; i++) {
            Sequence seq = current.getSequence(tagPath[i]);
            if (seq == null || seq.isEmpty()) return null;
            current = seq.get(0); // 默认只取第一个 item
            if (current == null) return null;
        }

        return current;
    }
}