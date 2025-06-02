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
import java.io.IOException;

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

    public static byte[] getNestedBytes(Attributes root, int[] tagPath) {
        Attributes current = getNestedAttribute(root, tagPath);
        if (current == null) {
            return new byte[0];
        }
        int finalTag = tagPath[tagPath.length - 1];
        try {
            return current.getBytes(finalTag);
        } catch (IOException e) {
            return new byte[0];
        }
    }

    public static String[] getNestedStrings(Attributes root, int[] tagPath) {
        Attributes current = getNestedAttribute(root, tagPath);
        if (current == null) {
            return new String[0];
        }
        int finalTag = tagPath[tagPath.length - 1];
        return current.getStrings(finalTag);
    }


    private static boolean isItemIndex(int tag) {
        return tag < 0x00080000; // 非法 DICOM tag，判定为 item index
    }

    public static void setNestedString(Attributes root, int[] tagPath, VR vr, String value) {
        if (tagPath.length < 1) return;

        Attributes current = getOrCreateAttributes(root, tagPath);

        int finalTag = tagPath[tagPath.length - 1];
        current.setString(finalTag, vr, value);
    }

    private static Attributes getOrCreateAttributes(Attributes root, int[] tagPath) {
        Attributes current = root;
        for (int i = 0; i < tagPath.length - 1; i++) {
            int tag = tagPath[i];

            if ((i + 1) < tagPath.length && isItemIndex(tagPath[i + 1])) {
                // 当前是序列，下一位是 item 索引
                int itemIndex = tagPath[i + 1];
                Sequence seq = current.getSequence(tag);
                if (seq == null) {
                    seq = current.newSequence(tag, itemIndex + 1);
                }
                // 补齐 item 数量
                while (seq.size() <= itemIndex) {
                    seq.add(new Attributes());
                }
                current = seq.get(itemIndex);
                i++; // 跳过 item index
            } else {
                // 非序列层级 — DICOM 路径非法
                throw new IllegalArgumentException("路径中包含非序列层级，无法解析 tagPath");
            }
        }
        return current;
    }

    public static void setNestedFloat(Attributes attrs, int[] tagPath, VR vr, float value) {
        Attributes current = attrs;

        for (int i = 0; i < tagPath.length - 1; i++) {
            int tag = tagPath[i];
            Sequence seq = current.getSequence(tag);
            if (seq == null) {
                seq = current.newSequence(tag, 1);
                seq.add(new Attributes());
            } else if (seq.isEmpty()) {
                seq.add(new Attributes());
            }
            current = seq.get(0);
        }

        current.setFloat(tagPath[tagPath.length - 1], vr, value);
    }

    public static void setNestedBytes(Attributes attrs, int[] tagPath, VR vr, byte[] value) {
//        Attributes current = attrs;
//        for (int i = 0; i < tagPath.length - 1; i++) {
//            int tag = tagPath[i];
//            Sequence seq = current.getSequence(tag);
//            if (seq == null) {
//                seq = current.newSequence(tag, 1);
//                seq.add(new Attributes());
//            } else if (seq.isEmpty()) {
//                seq.add(new Attributes());
//            }
//            current = seq.get(0);
//        }
        Attributes current = getOrCreateAttributes(attrs, tagPath);
        current.setBytes(tagPath[tagPath.length - 1], vr, value);
    }

    public static void removeNestedTag(Attributes attrs, int[] tagPath) {
        if (tagPath == null || tagPath.length < 1) return;

        Attributes current = attrs;
        for (int i = 0; i < tagPath.length - 2; i += 2) {
            int sequenceTag = tagPath[i];
            int itemIndex = tagPath[i + 1];
            Sequence seq = current.getSequence(sequenceTag);
            if (seq == null || seq.size() <= itemIndex) return;
            current = seq.get(itemIndex);
        }

        current.remove(tagPath[tagPath.length - 1]);
    }

    public static Attributes getNestedAttribute(Attributes attrs, int[] tagPath) {
        Attributes current = attrs;
        for (int i = 0; i < tagPath.length-1; i++) {
            int tag = tagPath[i];

            Sequence seq = current.getSequence(tag);
            if (seq == null || seq.isEmpty()) {
                return null;
            }

            i++;
            if (tagPath[i] >= seq.size()) {
                return null;
            }
            current = seq.get(tagPath[i]);
            if (current == null) {
                return null;
            }
        }
        return current;
    }

    public static Attributes copyAttributesWithTag(Attributes dataset, int tag) {
        if (!dataset.contains(tag)) {
            return null;
        }
        Attributes copy = new Attributes(1);
        VR vr = dataset.getVR(tag);
        Object value = dataset.getValue(tag);
        copy.setValue(tag, vr, value);
        return copy;
    }

    public static boolean isPrivateCreatorTag(int tag) {
        int group = tag >>> 16;
        int element = tag & 0xFFFF;
        return (group & 1) != 0 && element >= 0x0010 && element <= 0x00FF;
    }

    /**
     * 判断是否是私有数据元素 (element: 0x1000 ~ 0x10FF)
     */
    public static boolean isPrivateDataElement(int tag) {
        int group = tag >>> 16;
        int element = tag & 0xFFFF;
        return (group & 1) != 0 && element >= 0x1000 && element <= 0x10FF;
    }

    public static boolean isPrivateGroup(int tag) {
        int group = tag >>> 16;
        return (group & 1) != 0;
    }

    /**
     * 判断是否是任何形式的私有 tag（包含 creator 或私有数据元素）
     */
    public static boolean isAnyPrivateTag(int tag) {
        return isPrivateCreatorTag(tag) || isPrivateDataElement(tag);
    }

//    /**
//     * 转为字符串形式，便于日志打印
//     */
//    public static String tagToString(int tag) {
//        return TagUtils.toString(tag);
//    }
}