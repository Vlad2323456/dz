import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import java.io.File;
import java.util.List;

public class Main {

    private static final String  pathToSrc = "src/main/resources/data/src_folder";
    private static final String pathToDst = "src/main/resources/data/dst_folder";



    public static void main(String[] args) {
        File fileSrcFolder = new File(pathToSrc);
        List<File> allFile = List.of(fileSrcFolder.listFiles());

        File[] firstListFile = new File[allFile.size() / 2];
        File[] secondListFile = new File[allFile.size() / 2];

        for (int i = 0; i < allFile.size() / 2; i++) {
            firstListFile[i] = allFile.get(i);
        }

        for (int i = 0; i < allFile.size() / 2; i++) {
            secondListFile[i] = allFile.get(i + allFile.size() / 2);
        }

        SoundСhange soundСhangeFirstThread = new SoundСhange(pathToDst , firstListFile);
        SoundСhange soundСhangeSecondThread = new SoundСhange(pathToDst , secondListFile);
        new Thread(soundСhangeFirstThread).start();
        new Thread(soundСhangeSecondThread).start();
    }
}

/*
    todo
     семпл - измерение звука за определенное время , определяестя в кол-ве .
     программа убирает каждый 2 семпл , время между оставшимися семплами увеличивается в 2 раза .
     почемум длительность звука не меняется :
     длительность =
     количество семплов (в исходной мелодии 44100 семплов , в новой 22050 ) /
     частота дескретезации (совокупность семплов за определенное время , в исходной 44100 гц ,
     в новой 22050 гц если каналов вывода больше 1 делить на кол-во каналов вывода)
     дескретезация - процес ссумирования семплов результатом является frame за определенный промежутов времени ,
     нужна когда звук дублируется , (1 - колонка , 2 - левый и правый наушник )
 */
class SoundСhange extends  Thread{
    private String dst ;
    private File[] filesAllSound ;

    public SoundСhange(String dst, File[] filesAllSound) {
        this.dst = dst;
        this.filesAllSound = filesAllSound;
    }

    @Override
    public void run() {
        try {
            for(File currentFile : filesAllSound) {
                AudioInputStream originalAudioInputStream = AudioSystem.getAudioInputStream(currentFile);

                /*
                    todo
                      AudioFormat :
                      как часто нужно фиксировать звук (частота)
                      сколько место заниммает одно измерение
                      измерение для одного вывода или нескольких (каналы)
                      originalAudioFormat :
                      описывает что измеряет звук 44100 в секунду
                 */
                AudioFormat originalAudioFormat = originalAudioInputStream.getFormat();

                /*
                    todo
                     новый формат с половинной частотой
                     за счет newAudioFormat новая мелодия будет иметь размер +- в 2 раза меньше ,
                     но длится столько же по времени сколько исходная .
                     newAudioFormat - описывает что измеряет звук 22050 в секунду
                 */
                AudioFormat newAudioFormat = new AudioFormat(
                        // todo тип кодирования
                        originalAudioFormat.getEncoding() ,
                        /* todo
                            частота дескритезации так же как fps для видео (сколько отдельных измерений в секунду)
                            1 число для левого + 1 для правого уха (в случае со стерео)
                         */
                        originalAudioFormat.getSampleRate() / 2 ,
                        // todo getSampleSizeInBits сколько бит уходит на семпл
                        originalAudioFormat.getSampleSizeInBits() ,
                        // todo getChannels - количетсво каналов
                        originalAudioFormat.getChannels() ,
                        // todo getFrameSize - размер фрейма в байта ,
                        originalAudioFormat.getFrameSize() ,
                        /*
                        todo getFrameRate частота фреймов ( элементов дескритезаци )
                         сколько наборов (совокупность семплов ) измерений в секунду
                         */
                        originalAudioFormat.getFrameRate() / 2,
                        // todo
                        originalAudioFormat.isBigEndian()
                );
                AudioInputStream newAudioInputStream =AudioSystem.getAudioInputStream(newAudioFormat, originalAudioInputStream);
                File output = new File(dst + "/" + currentFile.getName());

                AudioSystem.write(newAudioInputStream , AudioFileFormat.Type.WAVE , output);
            }
        } catch (Exception exception) {
            System.out.println("нет файла");
        }
    }
}